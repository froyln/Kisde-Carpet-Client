package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.potion.PotionUtils;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionItem.class)
public abstract class ItemPotionMixin {
    @Inject(method = "getUseDuration(Lnet/minecraft/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private void kisde$instantDrinkPotion(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (SingleplayerCarpetSettings.isActiveForClient() && SingleplayerCarpetSettings.instantDrinkPotion) {
            cir.setReturnValue(1);
        }
    }

    @Inject(
            method = "finishUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/living/LivingEntity;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD")
    )
    private void kisde$combinePotionDuration(ItemStack stack, World worldIn, LivingEntity entityLiving,
                                             CallbackInfoReturnable<ItemStack> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || SingleplayerCarpetSettings.combinePotionDuration <= 0) {
            return;
        }
        int cap = SingleplayerCarpetSettings.combinePotionDuration;
        for (StatusEffectInstance effect : PotionUtils.getPotionEffects(stack)) {
            if (effect.getEffect().isInstant()) continue;
            StatusEffectInstance existing = entityLiving.getEffectInstance(effect.getEffect());
            if (existing != null && existing.getAmplifier() == effect.getAmplifier()) {
                int combined = Math.min(cap, existing.getDuration() + effect.getDuration());
                entityLiving.addStatusEffect(new StatusEffectInstance(
                        effect.getEffect(), combined, effect.getAmplifier(),
                        effect.isAmbient(), effect.hasParticles()));
            }
        }
    }
}
