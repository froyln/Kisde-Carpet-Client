package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShulkerBox;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    public abstract boolean hasTagCompound();

    @Shadow
    public abstract Item getItem();

    @Inject(method = "getMaxStackSize()I", at = @At("HEAD"), cancellable = true)
    private void kisde$stackableShulkersPlayerInventory(CallbackInfoReturnable<Integer> cir) {
        if (SingleplayerCarpetSettings.stackableShulkersPlayerInventory
                && Boolean.TRUE.equals(SingleplayerMixinState.PLAYER_INVENTORY_STACKING.get())
                && !this.hasTagCompound()
                && this.getItem() instanceof ItemShulkerBox) {
            cir.setReturnValue(64);
        }
    }
}
