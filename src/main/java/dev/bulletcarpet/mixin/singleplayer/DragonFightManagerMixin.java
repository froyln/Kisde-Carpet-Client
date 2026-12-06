package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.world.end.DragonFightManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DragonFightManager.class)
public abstract class DragonFightManagerMixin {
    @Shadow
    private boolean previouslyKilled;

    @Inject(method = "processDragonDeath(Lnet/minecraft/entity/boss/EntityDragon;)V", at = @At("HEAD"))
    private void kisde$renewableDragonEggs(EntityDragon dragon, CallbackInfo ci) {
        if (dragon != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(dragon.world)
                && SingleplayerCarpetSettings.renewableDragonEggs) {
            this.previouslyKilled = false;
        }
    }
}
