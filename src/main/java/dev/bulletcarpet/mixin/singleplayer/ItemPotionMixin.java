package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemPotion.class)
public abstract class ItemPotionMixin {
    @Inject(method = "getMaxItemUseDuration(Lnet/minecraft/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private void kisde$instantDrinkPotion(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (SingleplayerCarpetSettings.isActiveForClient() && SingleplayerCarpetSettings.instantDrinkPotion) {
            cir.setReturnValue(1);
        }
    }
}
