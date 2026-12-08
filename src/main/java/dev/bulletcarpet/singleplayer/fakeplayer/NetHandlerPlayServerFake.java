package dev.bulletcarpet.singleplayer.fakeplayer;

import net.minecraft.server.MinecraftServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;
import net.minecraft.network.NetworkManager;

public class NetHandlerPlayServerFake extends NetHandlerPlayServer
{
    public NetHandlerPlayServerFake(MinecraftServer server, NetworkManager nm, EntityPlayerMP playerIn)
    {
        super(server, nm, playerIn);
    }

    public void sendPacket(final Packet<?> packetIn)
    {
    }

    @Override
    public void disconnect(net.minecraft.util.text.ITextComponent reason)
    {
        EntityPlayerMP owner = player;
        if (PlayerControlHelper.stop(owner, true)) {
            owner.connection.disconnect(reason);
        } else if (owner instanceof EntityPlayerMPFake) {
            ((EntityPlayerMPFake) owner).despawn();
        }
    }

    public void disconnect(String reason)
    {
    }
}



