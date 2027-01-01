package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.helpers.SupplierCounter;
import dev.bulletcarpet.singleplayer.helpers.WoolTool;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.LootInventoryBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Hopper;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HopperBlockEntity.class)
public abstract class TileEntityHopperMixin extends LootInventoryBlockEntity implements Hopper {
    @Shadow
    public abstract boolean isEmpty();

    @Shadow
    private boolean isFull() {
        return false;
    }

    @Shadow
    private boolean pushItem() {
        return false;
    }

    @Shadow
    private void setCooldown(int ticks) {
    }

    @Unique
    private int kisde$transferSlot = -1;

    @Unique
    private ItemStack kisde$transferOriginal = ItemStack.EMPTY;

    @Unique
    private DyeColor kisde$getPointingWool() {
        BlockPos target = this.pos.offset(HopperBlock.getFacing(this.getBlockMetadata()));
        return WoolTool.getWoolColorAtPosition(this.world, target);
    }

    @Unique
    private DyeColor kisde$getSupplierWool() {
        return WoolTool.getWoolColorAtPosition(this.world, this.pos.up());
    }

    @Unique
    private boolean kisde$isUnlimited() {
        return SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.hopperCountersUnlimitedSpeed
                && !"off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)
                && this.kisde$getPointingWool() != null;
    }

    @Inject(method = "transferItems()Z", at = @At("HEAD"))
    private void kisde$clearCooldownForUnlimited(CallbackInfoReturnable<Boolean> cir) {
        if (this.kisde$isUnlimited()) {
            this.setCooldown(0);
        }
    }

    @Redirect(
            method = "transferItems()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/entity/HopperBlockEntity;setCooldown(I)V")
    )
    private void kisde$unlimitedHopperLoop(HopperBlockEntity self, int ticks) {
        if (!this.kisde$isUnlimited()) {
            this.setCooldown(ticks);
            return;
        }
        for (int attempt = 1; attempt < Short.MAX_VALUE; attempt++) {
            boolean progress = !this.isEmpty() && this.pushItem();
            if (!this.isFull()) {
                progress = HopperBlockEntity.pullItem(this) || progress;
            }
            if (!progress) {
                break;
            }
        }
        this.setCooldown(0);
    }

    @Inject(method = "pushItem()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$hopperCounterOutput(CallbackInfoReturnable<Boolean> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || "off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)) {
            return;
        }
        DyeColor wool = this.kisde$getPointingWool();
        if (wool == null) {
            return;
        }
        String key = "all".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters) ? "all" : wool.serializeToString();
        HopperCounter counter = HopperCounter.getCounter(key);
        if (counter == null) {
            return;
        }
        for (int i = 0; i < this.getSize(); i++) {
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty()) {
                counter.add(this.world.getServer(), stack);
                this.setItem(i, ItemStack.EMPTY);
            }
        }
        cir.setReturnValue(Boolean.TRUE);
    }

    @Redirect(
            method = "pushItem()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/entity/HopperBlockEntity;removeItem(II)Lnet/minecraft/item/ItemStack;")
    )
    private ItemStack kisde$recordSupplierStack(HopperBlockEntity self, int index, int count) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.hopperNoItemCost) {
            this.kisde$transferSlot = index;
            this.kisde$transferOriginal = this.getItem(index).copy();
        } else {
            this.kisde$transferSlot = -1;
            this.kisde$transferOriginal = ItemStack.EMPTY;
        }
        return this.removeItem(index, count);
    }

    @Redirect(
            method = "pushItem()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/Inventory;markDirty()V")
    )
    private void kisde$restoreSupplierStack(Inventory targetInventory) {
        targetInventory.markDirty();
        if (this.kisde$transferSlot >= 0
                && !this.kisde$transferOriginal.isEmpty()
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.hopperNoItemCost) {
            DyeColor supplierColor = this.kisde$getSupplierWool();
            if (supplierColor != null) {
                ItemStack supplied = this.kisde$transferOriginal.copy();
                supplied.setSize(1);
                SupplierCounter.add(this.world.getServer(), supplierColor, supplied);
                this.setItem(this.kisde$transferSlot, this.kisde$transferOriginal);
            }
        }
        this.kisde$transferSlot = -1;
        this.kisde$transferOriginal = ItemStack.EMPTY;
    }

    @Inject(
            method = "pickUpItem(Lnet/minecraft/inventory/Inventory;Lnet/minecraft/inventory/Inventory;Lnet/minecraft/entity/ItemEntity;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void kisde$skipDeadItemEntity(Inventory source, Inventory destination, ItemEntity entity,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (entity != null && entity.removed
                && SingleplayerCarpetSettings.isActiveForServerWorld(entity.world)
                && SingleplayerCarpetSettings.hopperCountersUnlimitedSpeed) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
