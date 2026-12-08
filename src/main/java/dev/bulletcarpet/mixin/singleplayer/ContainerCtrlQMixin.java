package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Container.class)
public abstract class ContainerCtrlQMixin {
    @Shadow
    public List<Slot> inventorySlots;

    @Shadow
    public abstract void detectAndSendChanges();

    @Inject(
            method = "slotClick(IILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$ctrlQCraftingFix(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player,
                                        CallbackInfoReturnable<ItemStack> cir) {
        boolean stackingStarted = false;
        if (player != null
                && SingleplayerCarpetSettings.isActiveForWorld(player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
            stackingStarted = true;
        }
        if (clickTypeIn != ClickType.THROW
                || dragType != 1
                || slotId < 0
                || slotId >= this.inventorySlots.size()
                || player == null
                || !SingleplayerCarpetSettings.isActiveForServerWorld(player.world)
                || !SingleplayerCarpetSettings.ctrlQCraftingFix) {
            return;
        }
        Slot slot = this.inventorySlots.get(slotId);
        if (!(slot instanceof SlotCrafting) || !slot.getHasStack() || !slot.canTakeStack(player)) {
            return;
        }
        try {
            ItemStack reference = slot.getStack().copy();
            int safety = 0;
            while (slot.getHasStack() && safety++ < 64) {
                ItemStack current = slot.getStack();
                if (!ItemStack.areItemsEqual(reference, current) || !ItemStack.areItemStackTagsEqual(reference, current)) {
                    break;
                }
                ItemStack taken = slot.decrStackSize(current.getCount());
                slot.onTake(player, taken);
                player.dropItem(taken, true);
            }
            this.detectAndSendChanges();
        } finally {
            if (stackingStarted) {
                SingleplayerMixinState.endPlayerInventoryStacking();
            }
        }
        cir.setReturnValue(ItemStack.EMPTY);
    }

    @Inject(
            method = "slotClick(IILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("RETURN")
    )
    private void kisde$endContainerStacking(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player,
                                            CallbackInfoReturnable<ItemStack> cir) {
        if (player != null
                && SingleplayerCarpetSettings.isActiveForWorld(player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }
}
