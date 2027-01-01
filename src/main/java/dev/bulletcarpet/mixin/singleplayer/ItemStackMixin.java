package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShulkerBoxItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemStack.class, priority = 500)
public abstract class ItemStackMixin {
    @Shadow
    public abstract boolean hasNbt();

    @Shadow
    public abstract Item getItem();

    @Inject(method = "getMaxSize()I", at = @At("HEAD"), cancellable = true)
    private void kisde$stackableShulkersPlayerInventory(CallbackInfoReturnable<Integer> cir) {
        if (SingleplayerCarpetSettings.stackableShulkersPlayerInventory
                && SingleplayerMixinState.isPlayerInventoryStacking()
                && !this.hasNbt()
                && this.getItem() instanceof ShulkerBoxItem) {
            cir.setReturnValue(64);
        }
    }
}
