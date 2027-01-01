package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(InventoryMenu.class)
public abstract class ContainerCtrlQMixin {
    @Shadow
    public List<InventorySlot> slots;

    @Shadow
    public abstract void updateListeners();

    @Inject(
            method = "onClickSlot(IILnet/minecraft/inventory/menu/ActionType;Lnet/minecraft/entity/living/player/PlayerEntity;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$ctrlQCraftingFix(int slotId, int dragType, ActionType clickTypeIn, PlayerEntity player,
                                        CallbackInfoReturnable<ItemStack> cir) {
        boolean stackingStarted = false;
        if (player != null
                && SingleplayerCarpetSettings.isActiveForWorld(player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
            stackingStarted = true;
        }
        if (clickTypeIn != ActionType.THROW
                || dragType != 1
                || slotId < 0
                || slotId >= this.slots.size()
                || player == null
                || !SingleplayerCarpetSettings.isActiveForServerWorld(player.world)
                || !SingleplayerCarpetSettings.ctrlQCraftingFix) {
            return;
        }
        InventorySlot slot = this.slots.get(slotId);
        if (!(slot instanceof CraftingResultSlot) || !slot.hasItem() || !slot.canPickUp(player)) {
            return;
        }
        try {
            ItemStack reference = slot.getItem().copy();
            int safety = 0;
            while (slot.hasItem() && safety++ < 64) {
                ItemStack current = slot.getItem();
                if (!ItemStack.matchesItem(reference, current) || !ItemStack.matchesNbt(reference, current)) {
                    break;
                }
                ItemStack taken = slot.removeItem(current.getSize());
                slot.onItemRemoved(player, taken);
                player.dropItem(taken, true);
            }
            this.updateListeners();
        } finally {
            if (stackingStarted) {
                SingleplayerMixinState.endPlayerInventoryStacking();
            }
        }
        cir.setReturnValue(ItemStack.EMPTY);
    }

    @Inject(
            method = "onClickSlot(IILnet/minecraft/inventory/menu/ActionType;Lnet/minecraft/entity/living/player/PlayerEntity;)Lnet/minecraft/item/ItemStack;",
            at = @At("RETURN")
    )
    private void kisde$endContainerStacking(int slotId, int dragType, ActionType clickTypeIn, PlayerEntity player,
                                            CallbackInfoReturnable<ItemStack> cir) {
        if (player != null
                && SingleplayerCarpetSettings.isActiveForWorld(player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }
}
