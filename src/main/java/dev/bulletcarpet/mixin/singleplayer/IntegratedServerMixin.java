package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import net.minecraft.server.integrated.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void kisde$onTick(CallbackInfo ci) {
        SingleplayerCarpetServer.onServerTick((IntegratedServer) (Object) this);
    }

    @Inject(method = "stopServer()V", at = @At("HEAD"))
    private void kisde$onStopServer(CallbackInfo ci) {
        SingleplayerCarpetServer.onServerStopping((IntegratedServer) (Object) this);
    }
}
