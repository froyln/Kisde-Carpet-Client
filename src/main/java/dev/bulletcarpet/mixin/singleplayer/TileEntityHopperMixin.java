package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.helpers.SupplierCounter;
import dev.bulletcarpet.singleplayer.helpers.WoolTool;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockHopper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TileEntityHopper.class)
public abstract class TileEntityHopperMixin extends TileEntityLockableLoot implements IHopper {
    @Shadow
    public abstract boolean isEmpty();

    @Shadow
    private boolean isFull() {
        return false;
    }

    @Shadow
    private boolean transferItemsOut() {
        return false;
    }

    @Shadow
    private void setTransferCooldown(int ticks) {
    }

    @Unique
    private int kisde$transferSlot = -1;

    @Unique
    private ItemStack kisde$transferOriginal = ItemStack.EMPTY;

    @Unique
    private EnumDyeColor kisde$getPointingWool() {
        BlockPos target = this.pos.offset(BlockHopper.getFacing(this.getBlockMetadata()));
        return WoolTool.getWoolColorAtPosition(this.world, target);
    }

    @Unique
    private EnumDyeColor kisde$getSupplierWool() {
        return WoolTool.getWoolColorAtPosition(this.world, this.pos.up());
    }

    @Unique
    private boolean kisde$isUnlimited() {
        return SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.hopperCountersUnlimitedSpeed
                && !"off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)
                && this.kisde$getPointingWool() != null;
    }

    @Inject(method = "updateHopper()Z", at = @At("HEAD"))
    private void kisde$clearCooldownForUnlimited(CallbackInfoReturnable<Boolean> cir) {
        if (this.kisde$isUnlimited()) {
            this.setTransferCooldown(0);
        }
    }

    @Redirect(
            method = "updateHopper()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityHopper;setTransferCooldown(I)V")
    )
    private void kisde$unlimitedHopperLoop(TileEntityHopper self, int ticks) {
        if (!this.kisde$isUnlimited()) {
            this.setTransferCooldown(ticks);
            return;
        }
        for (int attempt = 1; attempt < Short.MAX_VALUE; attempt++) {
            boolean progress = !this.isEmpty() && this.transferItemsOut();
            if (!this.isFull()) {
                progress = TileEntityHopper.pullItems(this) || progress;
            }
            if (!progress) {
                break;
            }
        }
        this.setTransferCooldown(0);
    }

    @Inject(method = "transferItemsOut()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$hopperCounterOutput(CallbackInfoReturnable<Boolean> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || "off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)) {
            return;
        }
        EnumDyeColor wool = this.kisde$getPointingWool();
        if (wool == null) {
            return;
        }
        String key = "all".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters) ? "all" : wool.getName();
        HopperCounter counter = HopperCounter.getCounter(key);
        if (counter == null) {
            return;
        }
        for (int i = 0; i < this.getSizeInventory(); i++) {
            ItemStack stack = this.getStackInSlot(i);
            if (!stack.isEmpty()) {
                counter.add(this.world.getMinecraftServer(), stack);
                this.setInventorySlotContents(i, ItemStack.EMPTY);
            }
        }
        cir.setReturnValue(Boolean.TRUE);
    }

    @Redirect(
            method = "transferItemsOut()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityHopper;decrStackSize(II)Lnet/minecraft/item/ItemStack;")
    )
    private ItemStack kisde$recordSupplierStack(TileEntityHopper self, int index, int count) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.hopperNoItemCost) {
            this.kisde$transferSlot = index;
            this.kisde$transferOriginal = this.getStackInSlot(index).copy();
        } else {
            this.kisde$transferSlot = -1;
            this.kisde$transferOriginal = ItemStack.EMPTY;
        }
        return this.decrStackSize(index, count);
    }

    @Redirect(
            method = "transferItemsOut()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/IInventory;markDirty()V")
    )
    private void kisde$restoreSupplierStack(IInventory targetInventory) {
        targetInventory.markDirty();
        if (this.kisde$transferSlot >= 0
                && !this.kisde$transferOriginal.isEmpty()
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.hopperNoItemCost) {
            EnumDyeColor supplierColor = this.kisde$getSupplierWool();
            if (supplierColor != null) {
                ItemStack supplied = this.kisde$transferOriginal.copy();
                supplied.setCount(1);
                SupplierCounter.add(this.world.getMinecraftServer(), supplierColor, supplied);
                this.setInventorySlotContents(this.kisde$transferSlot, this.kisde$transferOriginal);
            }
        }
        this.kisde$transferSlot = -1;
        this.kisde$transferOriginal = ItemStack.EMPTY;
    }

    @Inject(
            method = "putDropInInventoryAllSlots(Lnet/minecraft/inventory/IInventory;Lnet/minecraft/inventory/IInventory;Lnet/minecraft/entity/item/EntityItem;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void kisde$skipDeadItemEntity(IInventory source, IInventory destination, EntityItem entity,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (entity != null && entity.isDead
                && SingleplayerCarpetSettings.isActiveForServerWorld(entity.world)
                && SingleplayerCarpetSettings.hopperCountersUnlimitedSpeed) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
