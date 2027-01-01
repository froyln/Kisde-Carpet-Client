package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.integrated.IntegratedServer;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedServer.class)
public abstract class IntegratedServerMixin {
    @Inject(method = "init()Z", at = @At("RETURN"))
    private void kisde$onInit(CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            SingleplayerCarpetServer.onServerStarted((IntegratedServer) (Object) this);
        }
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lorg/apache/logging/log4j/Logger;info(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", ordinal = 0, remap = false)
    )
    private void kisde$suppressViewDistanceLog(Logger logger, String message, Object arg1, Object arg2) {
        IntegratedServer self = (IntegratedServer) (Object) this;
        if (SingleplayerCarpetServer.isActiveFor(self) && SingleplayerCarpetSettings.viewDistance >= 2) {
            return;
        }
        logger.info(message, arg1, arg2);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/PlayerManager;updateViewDistance(I)V")
    )
    private void kisde$preserveViewDistanceRule(PlayerManager playerList, int distance) {
        IntegratedServer self = (IntegratedServer) (Object) this;
        if (SingleplayerCarpetServer.isActiveFor(self) && SingleplayerCarpetSettings.viewDistance >= 2) {
            int target = SingleplayerCarpetSettings.viewDistance;
            if (playerList.getChunkViewDistance() != target) {
                playerList.updateViewDistance(target);
            }
            return;
        }
        playerList.updateViewDistance(distance);
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void kisde$onTick(CallbackInfo ci) {
        IntegratedServer self = (IntegratedServer) (Object) this;
        if (SingleplayerCarpetServer.isActiveFor(self)
                && SingleplayerCarpetSettings.viewDistance >= 2
                && self.getPlayerManager() != null
                && self.getPlayerManager().getChunkViewDistance() != SingleplayerCarpetSettings.viewDistance) {
            self.getPlayerManager().updateViewDistance(SingleplayerCarpetSettings.viewDistance);
        }
        SingleplayerCarpetServer.onServerTick(self);
    }

    @Inject(method = "shutdown()V", at = @At("HEAD"))
    private void kisde$onStopServer(CallbackInfo ci) {
        SingleplayerCarpetServer.onServerStopping((IntegratedServer) (Object) this);
    }
}
