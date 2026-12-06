package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldServer.class)
public abstract class WorldServerSleepMixin {
    @Shadow
    private boolean allPlayersSleeping;

    @Inject(method = "areAllPlayersAsleep()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$sleepingThreshold(CallbackInfoReturnable<Boolean> cir) {
        World self = (World) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self)
                || SingleplayerCarpetSettings.sleepingThreshold >= 100) {
            return;
        }
        int total = 0;
        int sleeping = 0;
        for (EntityPlayer player : self.playerEntities) {
            if (!player.isSpectator()) {
                total++;
                if (player.isPlayerFullyAsleep()) {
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
