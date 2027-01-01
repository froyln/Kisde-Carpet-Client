package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.world.dimension.end.DragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DragonFight.class)
public abstract class DragonFightManagerMixin {
    @Shadow
    private boolean dragonPreviouslyKilled;

    @Inject(method = "onDragonKilled(Lnet/minecraft/entity/living/mob/monster/boss/EnderDragonEntity;)V", at = @At("HEAD"))
    private void kisde$renewableDragonEggs(EnderDragonEntity dragon, CallbackInfo ci) {
        if (dragon != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(dragon.world)
                && SingleplayerCarpetSettings.renewableDragonEggs) {
            this.dragonPreviouslyKilled = false;
        }
    }
}
