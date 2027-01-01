package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class NetHandlerWorldEditCUIMixin {
    @Shadow
    public ServerPlayerEntity player;

    @Inject(
            method = "handleCustomPayload(Lnet/minecraft/network/packet/c2s/play/CustomPayloadC2SPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketUtils;ensureOnSameThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/handler/PacketHandler;Lnet/minecraft/util/BlockableEventLoop;)V", shift = At.Shift.AFTER)
    )
    private void kisde$worldEditCuiPayload(CustomPayloadC2SPacket packetIn, CallbackInfo ci) {
        if (this.player == null || packetIn == null) {
            return;
        }
        String channel = packetIn.getChannel();
        if (("WECUI".equals(channel) || "REGISTER".equals(channel))
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && WorldEditBridge.worldEditPresent) {
            WorldEditBridge.onCustomPayload(packetIn, this.player);
        }
    }
}
