package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntity.class)
public abstract class EntityLivingBaseCollisionMixin {
    @Inject(method = "isGrownUp()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$duplicationFixPortalEntitys(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.removed
                && SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.duplicationFixPortalEntitys) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
    @Inject(method = "pushAwayCollidingEntities()V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipNearbyEntityCollision(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (SingleplayerCarpetSettings.hasCreativeNoClipNoEntityCollision(self)) {
            ci.cancel();
            return;
        }
        if (self instanceof PlayerEntity
                && SingleplayerCarpetSettings.isActiveForWorld(self.world)
                && SingleplayerCarpetSettings.disablePlayerCollision) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "pushAwayCollidingEntities()V",
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 2, remap = false)
    )
    private int kisde$maxEntityCollisions(List<?> list) {
        Entity self = (Entity) (Object) this;
        int size = list.size();
        if (SingleplayerCarpetSettings.isActiveForWorld(self.world)
                && SingleplayerCarpetSettings.maxEntityCollisions > 0) {
            return Math.min(size, SingleplayerCarpetSettings.maxEntityCollisions);
        }
        return size;
    }
}
