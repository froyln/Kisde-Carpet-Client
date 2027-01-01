package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WanderAroundGoal.class)
public abstract class EntityAIWanderMixin {
    @Shadow
    @Final
    protected PathFinderMobEntity entity;

    @Inject(method = "canStart()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$disableWandering(CallbackInfoReturnable<Boolean> cir) {
        if (this.entity != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.entity.world)
                && SingleplayerCarpetSettings.disableWandering) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
