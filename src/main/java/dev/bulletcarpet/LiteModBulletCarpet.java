package dev.bulletcarpet;


import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import malilib.event.ClientWorldChangeHandler;
import malilib.registry.Registry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;

public class LiteModBulletCarpet implements ClientModInitializer {
    private static final List<String> CHANNELS = Arrays.asList("bc:paste_ack", "pca:update_be", "bc:inv_ack",
            "bc:schem_rules", AnvilSync.CHANNEL, SharedSchematics.CHANNEL);
    private static final Set<String> SERVER_CHANNELS = new HashSet<>();
    private static ClientPlayNetworkHandler channelConnection;
    public static final String SCHEMATIC_RULES = "bc:schem_rules";
    private static ClientPlayNetworkHandler rulesConnection;
    private static boolean saveInventories;
    private static boolean pasteInventories;

    public static boolean canSaveInventories() {
        return !serverHasChannel(SCHEMATIC_RULES) ||
                (rulesConnection == Minecraft.getInstance().getNetworkHandler() && saveInventories);
    }

    public static boolean canPasteInventories() {
        return !serverHasChannel(SCHEMATIC_RULES) ||
                (rulesConnection == Minecraft.getInstance().getNetworkHandler() && pasteInventories);
    }

    public static void onSchematicRules(PacketByteBuf data) {
        if (data.readableBytes() != 2) return;
        saveInventories = data.readBoolean();
        pasteInventories = data.readBoolean();
        Minecraft mc = Minecraft.getInstance();
        rulesConnection = mc.getNetworkHandler();
        if (mc.screen != null && "litematica.gui.SaveSchematicFromAreaScreen".equals(mc.screen.getClass().getName())) {
            try {
                java.lang.reflect.Method refresh = mc.screen.getClass().getDeclaredMethod("reAddActiveWidgets");
                refresh.setAccessible(true);
                refresh.invoke(mc.screen);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to refresh schematic inventory options", e);
            }
        }
    }
    @Override
    public void initClient() {
        Registry.INITIALIZATION_DISPATCHER.registerInitializationHandler(() -> {
            Registry.TICK_EVENT_DISPATCHER.registerClientTickHandler(this::onTick);
            // Client ticks stop outside a world, so the end of a connection has to be handled here
            Registry.CLIENT_WORLD_CHANGE_EVENT_DISPATCHER.registerClientWorldChangeHandler(new ClientWorldChangeHandler() {
                @Override
                public void onPostClientWorldChange(ClientWorld worldBefore, ClientWorld worldAfter) {
                    if (worldAfter == null) onTick();
                }
            });
        });
    }

    public static litematica.selection.AreaSelection refreshCaptureOrigin(litematica.selection.AreaSelection selection) {
        ((dev.bulletcarpet.mixin.AreaSelectionOriginAccessor) (Object) selection).bulletcarpet$refreshCalculatedOrigin();
        return selection;
    }

    public static boolean canCaptureOnServer() {
        return serverHasChannel("bulletcarpet:paste") && Minecraft.getInstance().player.canUseCommand(2, "");
    }

    public static boolean isAssistedPasteEnabled() {
        return serverHasChannel("bulletcarpet:paste");
    }

    public static boolean serverHasChannel(String channel) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.world != null && minecraft.player != null && !minecraft.isSingleplayer() &&
                channelConnection == minecraft.getNetworkHandler() && SERVER_CHANNELS.contains(channel);
    }

    /** Tells the server which channels this client reads. */
    public static void onJoin(ClientPlayNetworkHandler handler) {
        ByteBuf names = Unpooled.wrappedBuffer(String.join("\0", CHANNELS).getBytes(StandardCharsets.UTF_8));
        handler.sendPacket(new CustomPayloadC2SPacket("REGISTER", new PacketByteBuf(names)));
    }

    /** Remembers which channels the server reads; they can arrive before the player has joined. */
    public static void onServerChannels(ClientPlayNetworkHandler handler, boolean register, PacketByteBuf data) {
        if (channelConnection != handler) {
            channelConnection = handler;
            SERVER_CHANNELS.clear();
        }
        List<String> names = parseChannels(data);
        if (register) SERVER_CHANNELS.addAll(names);
        else SERVER_CHANNELS.removeAll(names);
    }

    static List<String> parseChannels(ByteBuf data) {
        return Arrays.asList(data.toString(StandardCharsets.UTF_8).split("\0"));
    }

    private void onTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (rulesConnection != null && rulesConnection != minecraft.getNetworkHandler()) {
            rulesConnection = null;
            saveInventories = false;
            pasteInventories = false;
        }
        ServerInventoryPreview.instance().onRunGameLoop(minecraft);
        SharedSchematics.INSTANCE.tick(minecraft);
    }
}
