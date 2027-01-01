package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PrimedTntEntity.class)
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
    public abstract void setFuseTimer(int fuseIn);

    @Inject(
            method = "<init>(Lnet/minecraft/world/World;DDDLnet/minecraft/entity/living/LivingEntity;)V",
            at = @At("RETURN")
    )
    private void kisde$tntRules(World worldIn, double x, double y, double z,
                                LivingEntity igniter, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForWorld(worldIn)) {
            return;
        }
        if (SingleplayerCarpetSettings.tntFuseLength != 80) {
            this.setFuseTimer(SingleplayerCarpetSettings.tntFuseLength);
        }
        if (SingleplayerCarpetSettings.removeTNTVelocity) {
            this.velocityX = 0.0D;
            this.velocityY = 0.0D;
            this.velocityZ = 0.0D;
        } else if (SingleplayerCarpetSettings.tntPrimerMomentumRemoved) {
            this.velocityX = 0.0D;
            this.velocityZ = 0.0D;
        } else if (SingleplayerCarpetSettings.hardcodeTNTangle >= 0.0D) {
            float rad = (float) SingleplayerCarpetSettings.hardcodeTNTangle;
            this.velocityX = (double) (-((float) Math.sin(rad)) * 0.02F);
            this.velocityZ = (double) (-((float) Math.cos(rad)) * 0.02F);
        } else if (SingleplayerCarpetSettings.TNTAdjustableRandomAngle) {
            double rad = Math.random() * Math.PI * 2.0D;
            this.velocityX = -Math.sin(rad) * 0.02D;
            this.velocityZ = -Math.cos(rad) * 0.02D;
        }
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/PrimedTntEntity;move(Lnet/minecraft/entity/MoverType;DDD)V")
    )
    private void kisde$tntMovementOptimization(PrimedTntEntity self, MoverType type, double x, double y, double z) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.TNTmovementOptimization
                || this.getServer() == null) {
            this.move(type, x, y, z);
            return;
        }
        int tick = this.getServer().getTicks();
        double[] c = SingleplayerMixinState.TNT_MOVE_CACHE;
        boolean[] cb = SingleplayerMixinState.TNT_MOVE_BOOL_CACHE;
        if (SingleplayerMixinState.tntMoveCacheTime == tick
                && SingleplayerMixinState.tntMoveCacheDim == this.dimension
                && c[0] == this.x && c[1] == this.y && c[2] == this.z
                && c[3] == this.velocityX && c[4] == this.velocityY && c[5] == this.velocityZ) {
            this.setPosition(c[6], c[7], c[8]);
            this.velocityX = c[9];
            this.velocityY = c[10];
            this.velocityZ = c[11];
            this.collidingHorizontally = cb[0];
            this.onGround = cb[1];
            return;
        }
        c[0] = this.x;
        c[1] = this.y;
        c[2] = this.z;
        c[3] = this.velocityX;
        c[4] = this.velocityY;
        c[5] = this.velocityZ;
        SingleplayerMixinState.tntMoveCacheTime = tick;
        SingleplayerMixinState.tntMoveCacheDim = this.dimension;
        this.move(type, x, y, z);
        if (!this.removed) {
            c[6] = this.x;
            c[7] = this.y;
            c[8] = this.z;
            c[9] = this.velocityX;
            c[10] = this.velocityY;
            c[11] = this.velocityZ;
            cb[0] = this.collidingHorizontally;
            cb[1] = this.onGround;
        } else {
            c[0] = Double.MAX_VALUE;
        }
    }

    @Inject(
            method = "tick()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/PrimedTntEntity;onGround:Z", opcode = Opcodes.GETFIELD)
    )
    private void kisde$mergeTNTOnGround(CallbackInfo ci) {
        if (!this.onGround
                || this.world.isClient
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.mergeTNT) {
            return;
        }
        if (this.kisde$mergeBool && this.velocityX == 0.0D && this.velocityY == 0.0D && this.velocityZ == 0.0D) {
            this.kisde$mergeBool = false;
            for (Entity entity : this.world.getEntities(this, this.getShape())) {
                if (entity instanceof PrimedTntEntity && !entity.removed) {
                    PrimedTntEntity other = (PrimedTntEntity) entity;
                    EntityTNTPrimedMixin otherMixin = (EntityTNTPrimedMixin) (Object) other;
                    if (other.velocityX == 0.0D && other.velocityY == 0.0D && other.velocityZ == 0.0D
                            && this.x == other.x && this.y == other.y && this.z == other.z
                            && this.fuse == otherMixin.fuse) {
                        this.kisde$mergedTNT += otherMixin.kisde$mergedTNT;
                        other.remove();
                    }
                }
            }
        }
    }

    @Inject(
            method = "tick()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/PrimedTntEntity;fuse:I", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private void kisde$trackTNTMoved(CallbackInfo ci) {
        if (!this.world.isClient && (this.velocityY != 0.0D || this.velocityX != 0.0D || this.velocityZ != 0.0D)) {
            this.kisde$mergeBool = true;
        }
    }

    @Inject(method = "explode()V", at = @At("TAIL"))
    private void kisde$explodeMergedTNT(CallbackInfo ci) {
        if (this.kisde$mergedTNT > 1 && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)) {
            for (int i = 1; i < this.kisde$mergedTNT; i++) {
                this.world.explode(this, this.x, this.y + (double) (this.height / 16.0F), this.z, 4.0F, true);
            }
        }
    }
}
