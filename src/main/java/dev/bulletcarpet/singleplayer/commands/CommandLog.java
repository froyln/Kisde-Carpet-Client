package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.mixin.singleplayer.SPacketPlayerListHeaderFooterAccessor;
import dev.bulletcarpet.singleplayer.helpers.MobcapHelper;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketPlayerListHeaderFooter;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CommandLog extends CommandBase {
    private static final List<String> LOGGERS = Arrays.asList("tps", "mobcaps", "clear");
    private static final Map<UUID, Set<String>> SUBS = new HashMap<>();

    public static void clear() {
        SUBS.clear();
    }

    public static void tick(MinecraftServer server) {
        int interval = SingleplayerCarpetSettings.updateTabEveryGametick ? 1 : 20;
        if (SUBS.isEmpty() || (server.getTickCounter() % interval != 0)) {
            return;
        }
        long[] times = server.tickTimeArray;
        long sum = 0L;
        for (long t : times) sum += t;
        double avgMspt = (sum / (double) Math.max(1, times.length)) * 1.0E-6D;
        double tps = Math.min(TickSpeedHelper.tickrate, 1000.0D / Math.max(1.0D, avgMspt));

        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if (player.connection == null) continue;
            Set<String> active = SUBS.get(player.getUniqueID());
            if (active == null || active.isEmpty()) continue;
            StringBuilder footer = new StringBuilder();
            if (active.contains("tps")) {
                footer.append(String.format("TPS: %.1f  MSPT: %.1f", tps, avgMspt));
            }
            if (active.contains("mobcaps")) {
                WorldServer ws = player.getServerWorld();
                int chunks = MobcapHelper.countEligibleSpawningChunks(ws);
                int ho = ws.countEntities(EnumCreatureType.MONSTER.getCreatureClass());
                int hoCap = MobcapHelper.getMobcap(EnumCreatureType.MONSTER, chunks);
                int pa = ws.countEntities(EnumCreatureType.CREATURE.getCreatureClass());
                int paCap = MobcapHelper.getMobcap(EnumCreatureType.CREATURE, chunks);
                int am = ws.countEntities(EnumCreatureType.AMBIENT.getCreatureClass());
                int amCap = MobcapHelper.getMobcap(EnumCreatureType.AMBIENT, chunks);
                int wa = ws.countEntities(EnumCreatureType.WATER_CREATURE.getCreatureClass());
                int waCap = MobcapHelper.getMobcap(EnumCreatureType.WATER_CREATURE, chunks);
                if (footer.length() > 0) footer.append("\n");
                footer.append(String.format("HO: %d/%d  PA: %d/%d  AM: %d/%d  WA: %d/%d",
                        ho, hoCap, pa, paCap, am, amCap, wa, waCap));
            }
            sendTabFooter(player, footer.toString());
        }
    }

    private static void sendTabFooter(EntityPlayerMP player, String text) {
        SPacketPlayerListHeaderFooter packet = new SPacketPlayerListHeaderFooter();
        SPacketPlayerListHeaderFooterAccessor accessor = (SPacketPlayerListHeaderFooterAccessor) packet;
        accessor.kisde$setHeader(new TextComponentString(""));
        accessor.kisde$setFooter(new TextComponentString(text == null ? "" : text));
        player.connection.sendPacket(packet);
    }

    @Override
    public String getName() {
        return "log";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/log <tps|mobcaps|clear>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandLog;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLog) {
            throw new CommandException("/log is disabled (/carpet commandLog true)");
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if (args.length == 0) {
            Set<String> active = SUBS.getOrDefault(player.getUniqueID(), Collections.emptySet());
            sender.sendMessage(new TextComponentString("Available loggers: tps, mobcaps, clear | Active: " + active));
            return;
        }
        String name = args[0].toLowerCase();
        if ("clear".equals(name)) {
            SUBS.remove(player.getUniqueID());
            sendTabFooter(player, "");
            sender.sendMessage(new TextComponentString("Cleared all HUD loggers."));
            return;
        }
        if (!"tps".equals(name) && !"mobcaps".equals(name)) {
            throw new CommandException("Unknown logger: " + name + " (available: tps, mobcaps, clear)");
        }
        Set<String> set = SUBS.computeIfAbsent(player.getUniqueID(), k -> new HashSet<>());
        if (set.contains(name)) {
            set.remove(name);
            if (set.isEmpty()) {
                SUBS.remove(player.getUniqueID());
                sendTabFooter(player, "");
            }
            sender.sendMessage(new TextComponentString("Unsubscribed from " + name));
        } else {
            set.add(name);
            sender.sendMessage(new TextComponentString("Subscribed to " + name));
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandLog) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, LOGGERS);
        }
        return Collections.emptyList();
    }
}
