package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.ThrownEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(ThrownEntity.class)
public abstract class EntityThrowableMixin extends Entity {
    @Shadow
    protected LivingEntity thrower;

    @Shadow
    private String throwerName;

    protected EntityThrowableMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "getThrower()Lnet/minecraft/entity/living/LivingEntity;", at = @At("HEAD"))
    private void kisde$fixedPearlBugs(CallbackInfoReturnable<LivingEntity> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.fixedPearlBugs
                || !(this.world instanceof ServerWorld)) {
            return;
        }
        if (this.throwerName == null) {
            if (this.thrower == null) {
                return;
            }
            this.throwerName = this.thrower.getName();
        }
        try {
            Entity entity = ((ServerWorld) this.world).getEntity(UUID.fromString(this.throwerName));
            if (!this.world.players.contains(entity)) {
                this.thrower = null;
            }
        } catch (IllegalArgumentException ignored) {
            this.thrower = null;
        }
    }
}
