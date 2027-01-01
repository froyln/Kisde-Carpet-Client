package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.mixin.singleplayer.SPacketPlayerListHeaderFooterAccessor;
import dev.bulletcarpet.singleplayer.helpers.MobcapHelper;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.network.packet.s2c.play.TabListS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CommandLog extends AbstractCommand {
    private static final List<String> LOGGERS = Arrays.asList("tps", "mobcaps", "clear");
    private static final Map<UUID, Set<String>> SUBS = new HashMap<>();

    public static void clear() {
        SUBS.clear();
    }

    public static void tick(MinecraftServer server) {
        int interval = SingleplayerCarpetSettings.updateTabEveryGametick ? 1 : 20;
        if (SUBS.isEmpty() || (server.getTicks() % interval != 0)) {
            return;
        }
        long[] times = server.averageTickTimes;
        long sum = 0L;
        for (long t : times) sum += t;
        double avgMspt = (sum / (double) Math.max(1, times.length)) * 1.0E-6D;
        double tps = Math.min(TickSpeedHelper.tickrate, 1000.0D / Math.max(1.0D, avgMspt));

        for (ServerPlayerEntity player : server.getPlayerManager().getAll()) {
            if (player.networkHandler == null) continue;
            Set<String> active = SUBS.get(player.getUuid());
            if (active == null || active.isEmpty()) continue;
            StringBuilder footer = new StringBuilder();
            if (active.contains("tps")) {
                footer.append(String.format("TPS: %.1f  MSPT: %.1f", tps, avgMspt));
            }
            if (active.contains("mobcaps")) {
                ServerWorld ws = player.getServerWorld();
                int chunks = MobcapHelper.countEligibleSpawningChunks(ws);
                int ho = ws.getEntityCount(MobCategory.MONSTER.getType());
                int hoCap = MobcapHelper.getMobcap(MobCategory.MONSTER, chunks);
                int pa = ws.getEntityCount(MobCategory.CREATURE.getType());
                int paCap = MobcapHelper.getMobcap(MobCategory.CREATURE, chunks);
                int am = ws.getEntityCount(MobCategory.AMBIENT.getType());
                int amCap = MobcapHelper.getMobcap(MobCategory.AMBIENT, chunks);
                int wa = ws.getEntityCount(MobCategory.WATER_CREATURE.getType());
                int waCap = MobcapHelper.getMobcap(MobCategory.WATER_CREATURE, chunks);
                if (footer.length() > 0) footer.append("\n");
                footer.append(String.format("HO: %d/%d  PA: %d/%d  AM: %d/%d  WA: %d/%d",
                        ho, hoCap, pa, paCap, am, amCap, wa, waCap));
            }
            sendTabFooter(player, footer.toString());
        }
    }

    private static void sendTabFooter(ServerPlayerEntity player, String text) {
        TabListS2CPacket packet = new TabListS2CPacket();
        SPacketPlayerListHeaderFooterAccessor accessor = (SPacketPlayerListHeaderFooterAccessor) packet;
        accessor.kisde$setHeader(new LiteralText(""));
        accessor.kisde$setFooter(new LiteralText(text == null ? "" : text));
        player.networkHandler.sendPacket(packet);
    }

    @Override
    public String getName() {
        return "log";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/log <tps|mobcaps|clear>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandLog;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLog) {
            throw new CommandException("/log is disabled (/carpet commandLog true)");
        }
        ServerPlayerEntity player = asPlayer(sender);
        if (args.length == 0) {
            Set<String> active = SUBS.getOrDefault(player.getUuid(), Collections.emptySet());
            sender.sendMessage(new LiteralText("Available loggers: tps, mobcaps, clear | Active: " + active));
            return;
        }
        String name = args[0].toLowerCase();
        if ("clear".equals(name)) {
            SUBS.remove(player.getUuid());
            sendTabFooter(player, "");
            sender.sendMessage(new LiteralText("Cleared all HUD loggers."));
            return;
        }
        if (!"tps".equals(name) && !"mobcaps".equals(name)) {
            throw new CommandException("Unknown logger: " + name + " (available: tps, mobcaps, clear)");
        }
        Set<String> set = SUBS.computeIfAbsent(player.getUuid(), k -> new HashSet<>());
        if (set.contains(name)) {
            set.remove(name);
            if (set.isEmpty()) {
                SUBS.remove(player.getUuid());
                sendTabFooter(player, "");
            }
            sender.sendMessage(new LiteralText("Unsubscribed from " + name));
        } else {
            set.add(name);
            sender.sendMessage(new LiteralText("Subscribed to " + name));
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandLog) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, LOGGERS);
        }
        return Collections.emptyList();
    }
}
