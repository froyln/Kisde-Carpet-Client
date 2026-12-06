package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerWorldEditCUIMixin {
    @Shadow
    public EntityPlayerMP player;

    @Inject(method = "processCustomPayload(Lnet/minecraft/network/play/client/CPacketCustomPayload;)V", at = @At("HEAD"))
    private void kisde$worldEditCuiPayload(CPacketCustomPayload packetIn, CallbackInfo ci) {
        if (this.player != null
                && packetIn != null
                && "WECUI".equals(packetIn.getChannelName())
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && WorldEditBridge.worldEditEnabled()) {
            WorldEditBridge.onCustomPayload(packetIn, this.player);
        }
    }
}
