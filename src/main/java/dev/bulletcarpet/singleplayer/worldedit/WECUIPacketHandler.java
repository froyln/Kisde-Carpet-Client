package dev.bulletcarpet.singleplayer.worldedit;

import java.nio.charset.Charset;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import com.sk89q.worldedit.LocalSession;

class WECUIPacketHandler {
    public static final Charset UTF_8_CHARSET = Charset.forName("UTF-8");

    public static void onCustomPayload(CustomPayloadC2SPacket rawPacket, ServerPlayerEntity player) {
        String channel = rawPacket.getChannel();
        if (CarpetWorldEdit.CUI_PLUGIN_CHANNEL.equals(channel)) {
            LocalSession session = CarpetWorldEdit.inst.getSession(player);
            PacketByteBuf buff = rawPacket.getData();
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
            PacketByteBuf buff = rawPacket.getData();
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
