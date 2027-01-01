package dev.bulletcarpet.singleplayer.fakeplayer;

import net.minecraft.network.Connection;
import net.minecraft.network.PacketFlow;

public class NetworkManagerFake extends Connection
{
    public NetworkManagerFake(PacketFlow p)
    {
        super(p);
    }

    public void disableAutoRead()
    {
    }
    public void checkDisconnected()
    {
    }
}
