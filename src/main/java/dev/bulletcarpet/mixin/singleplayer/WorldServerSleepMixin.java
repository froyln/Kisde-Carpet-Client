package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerWorld.class)
public abstract class WorldServerSleepMixin {
    @Shadow
    private boolean allPlayersSleeping;

    @Inject(method = "canSkipNight()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$sleepingThreshold(CallbackInfoReturnable<Boolean> cir) {
        World self = (World) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self)
                || SingleplayerCarpetSettings.sleepingThreshold >= 100) {
            return;
        }
        int total = 0;
        int sleeping = 0;
        for (PlayerEntity player : self.players) {
            if (!player.isSpectator()) {
                total++;
                if (player.isSleepingLongEnough()) {
                    sleeping++;
                }
            }
        }
        if (total > 0 && sleeping > 0 && (sleeping * 100 >= total * SingleplayerCarpetSettings.sleepingThreshold)) {
            this.allPlayersSleeping = true;
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
