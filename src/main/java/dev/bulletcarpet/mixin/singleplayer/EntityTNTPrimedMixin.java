package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityTNTPrimed.class)
public abstract class EntityTNTPrimedMixin extends Entity {
    @Shadow
    private int fuse;

    @Unique
    private int kisde$mergedTNT = 1;

    @Unique
    private boolean kisde$mergeBool = false;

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
        } else if (SingleplayerCarpetSettings.TNTAdjustableRandomAngle) {
            double rad = Math.random() * Math.PI * 2.0D;
            this.motionX = -Math.sin(rad) * 0.02D;
            this.motionZ = -Math.cos(rad) * 0.02D;
        }
    }

    @Inject(
            method = "onUpdate()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/item/EntityTNTPrimed;onGround:Z", opcode = Opcodes.GETFIELD)
    )
    private void kisde$mergeTNTOnGround(CallbackInfo ci) {
        if (!this.onGround
                || this.world.isRemote
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.mergeTNT) {
            return;
        }
        if (this.kisde$mergeBool && this.motionX == 0.0D && this.motionY == 0.0D && this.motionZ == 0.0D) {
            this.kisde$mergeBool = false;
            for (Entity entity : this.world.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox())) {
                if (entity instanceof EntityTNTPrimed && !entity.isDead) {
                    EntityTNTPrimed other = (EntityTNTPrimed) entity;
                    EntityTNTPrimedMixin otherMixin = (EntityTNTPrimedMixin) (Object) other;
                    if (other.motionX == 0.0D && other.motionY == 0.0D && other.motionZ == 0.0D
                            && this.posX == other.posX && this.posY == other.posY && this.posZ == other.posZ
                            && this.fuse == otherMixin.fuse) {
                        this.kisde$mergedTNT += otherMixin.kisde$mergedTNT;
                        other.setDead();
                    }
                }
            }
        }
    }

    @Inject(
            method = "onUpdate()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/item/EntityTNTPrimed;fuse:I", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private void kisde$trackTNTMoved(CallbackInfo ci) {
        if (!this.world.isRemote && (this.motionY != 0.0D || this.motionX != 0.0D || this.motionZ != 0.0D)) {
            this.kisde$mergeBool = true;
        }
    }

    @Inject(method = "explode()V", at = @At("TAIL"))
    private void kisde$explodeMergedTNT(CallbackInfo ci) {
        if (this.kisde$mergedTNT > 1 && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)) {
            for (int i = 1; i < this.kisde$mergedTNT; i++) {
                this.world.createExplosion(this, this.posX, this.posY + (double) (this.height / 16.0F), this.posZ, 4.0F, true);
            }
        }
    }
}
