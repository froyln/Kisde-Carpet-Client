package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLiving.class)
public abstract class EntityMobAIMixin {
    @Shadow
    @Final
    protected EntityAITasks tasks;

    @Inject(method = "updateEntityActionState()V", at = @At("TAIL"))
    private void kisde$displayMobAI(CallbackInfo ci) {
        EntityLiving self = (EntityLiving) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.displayMobAI) {
            return;
        }
        String active = SingleplayerMixinState.describeExecutingTasks(this.tasks);
        if (!active.isEmpty()) {
            self.setCustomNameTag(active);
            self.setAlwaysRenderNameTag(true);
        }
    }
}
