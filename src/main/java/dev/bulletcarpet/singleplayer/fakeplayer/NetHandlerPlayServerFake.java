package dev.bulletcarpet.singleplayer.fakeplayer;

import net.minecraft.network.Connection;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;

public class NetHandlerPlayServerFake extends ServerPlayNetworkHandler
{
    public NetHandlerPlayServerFake(MinecraftServer server, Connection nm, ServerPlayerEntity playerIn)
    {
        super(server, nm, playerIn);
    }

    public void sendPacket(final Packet<?> packetIn)
    {
    }

    @Override
    public void sendDisconnect(net.minecraft.text.Text reason)
    {
        ServerPlayerEntity owner = player;
        if (PlayerControlHelper.stop(owner, true)) {
            owner.networkHandler.sendDisconnect(reason);
        } else if (owner instanceof EntityPlayerMPFake) {
            ((EntityPlayerMPFake) owner).despawn();
        }
    }

    public void disconnect(String reason)
    {
    }
}



