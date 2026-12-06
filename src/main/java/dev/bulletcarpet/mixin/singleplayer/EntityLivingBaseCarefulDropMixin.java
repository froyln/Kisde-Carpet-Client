package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseCarefulDropMixin {
    @Unique
    private Entity kisde$previousDropper;

    @Inject(method = "onDeath(Lnet/minecraft/util/DamageSource;)V", at = @At("HEAD"))
    private void kisde$beginCarefulDrop(DamageSource cause, CallbackInfo ci) {
        this.kisde$previousDropper = CarefulDropHelper.begin(cause != null ? cause.getTrueSource() : null);
    }

    @Inject(method = "onDeath(Lnet/minecraft/util/DamageSource;)V", at = @At("RETURN"))
    private void kisde$endCarefulDrop(DamageSource cause, CallbackInfo ci) {
        CarefulDropHelper.end(this.kisde$previousDropper);
        this.kisde$previousDropper = null;
    }
}
