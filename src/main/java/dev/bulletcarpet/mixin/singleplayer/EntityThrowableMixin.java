package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(EntityThrowable.class)
public abstract class EntityThrowableMixin extends Entity {
    @Shadow
    protected EntityLivingBase thrower;

    @Shadow
    private String throwerName;

    protected EntityThrowableMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "getThrower()Lnet/minecraft/entity/EntityLivingBase;", at = @At("HEAD"))
    private void kisde$fixedPearlBugs(CallbackInfoReturnable<EntityLivingBase> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.fixedPearlBugs
                || !(this.world instanceof WorldServer)) {
            return;
        }
        if (this.throwerName == null) {
            if (this.thrower == null) {
                return;
            }
            this.throwerName = this.thrower.getName();
        }
        try {
            Entity entity = ((WorldServer) this.world).getEntityFromUuid(UUID.fromString(this.throwerName));
            if (!this.world.playerEntities.contains(entity)) {
                this.thrower = null;
            }
        } catch (IllegalArgumentException ignored) {
            this.thrower = null;
        }
    }
}
