package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.handler.ServerLoginNetworkHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLoginNetworkHandler.class)
public abstract class NetHandlerLoginServerMixin {
    @Shadow
    @Final
    private MinecraftServer server;

    @Shadow
    private int ticks;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void kisde$removeConnectionTimeout(CallbackInfo ci) {
        if (SingleplayerCarpetServer.isActiveFor(this.server)
                && SingleplayerCarpetSettings.removeConnectionTimeout
                && this.ticks > 500) {
            this.ticks = 0;
        }
    }
}
