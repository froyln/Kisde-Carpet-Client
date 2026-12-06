package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.world.World;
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

    @Inject(
            method = "onItemUseFinish(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD")
    )
    private void kisde$combinePotionDuration(ItemStack stack, World worldIn, EntityLivingBase entityLiving,
                                             CallbackInfoReturnable<ItemStack> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || SingleplayerCarpetSettings.combinePotionDuration <= 0) {
            return;
        }
        int cap = SingleplayerCarpetSettings.combinePotionDuration;
        for (PotionEffect effect : PotionUtils.getEffectsFromStack(stack)) {
            if (effect.getPotion().isInstant()) continue;
            PotionEffect existing = entityLiving.getActivePotionEffect(effect.getPotion());
            if (existing != null && existing.getAmplifier() == effect.getAmplifier()) {
                int combined = Math.min(cap, existing.getDuration() + effect.getDuration());
                entityLiving.addPotionEffect(new PotionEffect(
                        effect.getPotion(), combined, effect.getAmplifier(),
                        effect.getIsAmbient(), effect.doesShowParticles()));
            }
        }
    }
}
