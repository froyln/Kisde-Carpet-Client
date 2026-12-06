package dev.bulletcarpet.singleplayer.worldedit;

import java.nio.charset.Charset;

import com.sk89q.worldedit.LocalSession;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;

class WECUIPacketHandler {
    public static final Charset UTF_8_CHARSET = Charset.forName("UTF-8");

    public static void onCustomPayload(CPacketCustomPayload rawPacket, EntityPlayerMP player) {
        String channel = rawPacket.getChannelName();
        if (CarpetWorldEdit.CUI_PLUGIN_CHANNEL.equals(channel)) {
            LocalSession session = CarpetWorldEdit.inst.getSession(player);
            PacketBuffer buff = rawPacket.getBufferData();
            int readerIndex = buff.readerIndex();
            byte[] bytes = new byte[buff.readableBytes()];
            buff.getBytes(readerIndex, bytes);
            String text = new String(bytes, UTF_8_CHARSET);
            if (!session.hasCUISupport()) {
                session.handleCUIInitializationMessage(text);
            }
            if (session.hasCUISupport()) {
                session.dispatchCUISelection(CarpetWorldEdit.inst.wrap(player));
            }
        } else if ("REGISTER".equals(channel)) {
            LocalSession session = CarpetWorldEdit.inst.getSession(player);
            if (session.hasCUISupport()) {
                return;
            }
            PacketBuffer buff = rawPacket.getBufferData();
            int readerIndex = buff.readerIndex();
            byte[] bytes = new byte[buff.readableBytes()];
            buff.getBytes(readerIndex, bytes);
            String channels = new String(bytes, UTF_8_CHARSET);
            for (String ch : channels.split("\0")) {
                if (CarpetWorldEdit.CUI_PLUGIN_CHANNEL.equals(ch)) {
                    session.handleCUIInitializationMessage("v|4");
                    session.dispatchCUISelection(CarpetWorldEdit.inst.wrap(player));
                    break;
                }
            }
        }
    }
}
