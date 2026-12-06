package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityTNTPrimed.class)
public abstract class EntityTNTPrimedMixin extends Entity {
    protected EntityTNTPrimedMixin(World worldIn) {
        super(worldIn);
    }

    @Shadow
    public abstract void setFuse(int fuseIn);

    @Inject(
            method = "<init>(Lnet/minecraft/world/World;DDDLnet/minecraft/entity/EntityLivingBase;)V",
            at = @At("RETURN")
    )
    private void kisde$tntRules(World worldIn, double x, double y, double z,
                                EntityLivingBase igniter, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForWorld(worldIn)) {
            return;
        }
        if (SingleplayerCarpetSettings.tntFuseLength != 80) {
            this.setFuse(SingleplayerCarpetSettings.tntFuseLength);
        }
        if (SingleplayerCarpetSettings.removeTNTVelocity) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
        } else if (SingleplayerCarpetSettings.tntPrimerMomentumRemoved) {
            this.motionX = 0.0D;
            this.motionZ = 0.0D;
        } else if (SingleplayerCarpetSettings.hardcodeTNTangle >= 0.0D) {
            double rad = Math.toRadians(SingleplayerCarpetSettings.hardcodeTNTangle);
            this.motionX = -Math.sin(rad) * 0.02D;
            this.motionZ = -Math.cos(rad) * 0.02D;
        }
    }
}
