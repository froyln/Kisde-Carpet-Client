package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class EntityLivingBaseCarefulDropMixin {
    @Unique
    private Entity kisde$previousDropper;

    @Unique
    private boolean kisde$carefulDropActive;

    @Inject(method = "die(Lnet/minecraft/entity/damage/DamageSource;)V", at = @At("HEAD"))
    private void kisde$beginCarefulDrop(DamageSource cause, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.carefulDrop) {
            this.kisde$carefulDropActive = true;
            this.kisde$previousDropper = CarefulDropHelper.begin(cause != null ? cause.getAttacker() : null);
        } else {
            this.kisde$carefulDropActive = false;
            this.kisde$previousDropper = null;
        }
    }

    @Inject(method = "die(Lnet/minecraft/entity/damage/DamageSource;)V", at = @At("RETURN"))
    private void kisde$endCarefulDrop(DamageSource cause, CallbackInfo ci) {
        if (this.kisde$carefulDropActive) {
            CarefulDropHelper.end(this.kisde$previousDropper);
            this.kisde$previousDropper = null;
            this.kisde$carefulDropActive = false;
        }
    }
}
