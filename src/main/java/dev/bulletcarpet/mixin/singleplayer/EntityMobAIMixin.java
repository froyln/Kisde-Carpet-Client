package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.living.mob.MobEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class EntityMobAIMixin {
    @Shadow
    @Final
    protected GoalSelector goalSelector;

    @Inject(method = "serverTickAi()V", at = @At("TAIL"))
    private void kisde$displayMobAI(CallbackInfo ci) {
        MobEntity self = (MobEntity) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.displayMobAI) {
            return;
        }
        String active = SingleplayerMixinState.describeExecutingTasks(this.goalSelector);
        if (!active.isEmpty()) {
            self.setCustomName(active);
            self.setCustomNameVisible(true);
        }
    }
}
