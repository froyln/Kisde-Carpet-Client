package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommandProfile extends CommandBase {
    @Override
    public String getName() {
        return "profile";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/profile [entities|health]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandProfile;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandProfile) {
            throw new CommandException("/profile is disabled (/carpet commandProfile true)");
        }
        long[] times = server.tickTimeArray;
        long sum = 0L;
        for (long t : times) sum += t;
        double avgMspt = (sum / (double) Math.max(1, times.length)) * 1.0E-6D;
        double tps = Math.min(TickSpeedHelper.tickrate, 1000.0D / Math.max(1.0D, avgMspt));
        sender.sendMessage(new TextComponentString(String.format(
                "Profile summary: %.2f mspt (%.2f TPS)", avgMspt, tps)));

        Map<String, Integer> entityCounts = new HashMap<>();
        Map<String, Integer> teCounts = new HashMap<>();
        for (WorldServer ws : server.worlds) {
            if (ws == null) continue;
            for (Entity e : ws.loadedEntityList) {
                String k;
                if (e instanceof EntityPlayer) {
                    k = "player";
                } else {
                    ResourceLocation key = EntityList.getKey(e);
                    k = key != null ? key.getPath() : e.getName();
                }
                entityCounts.put(k, entityCounts.getOrDefault(k, 0) + 1);
            }
            for (TileEntity te : ws.loadedTileEntityList) {
                ResourceLocation key = TileEntity.getKey(te.getClass());
                String k = key != null ? key.getPath() : te.getClass().getSimpleName();
                teCounts.put(k, teCounts.getOrDefault(k, 0) + 1);
            }
        }
        sendTop(sender, "Top Entities", entityCounts);
        sendTop(sender, "Top TileEntities", teCounts);
    }

    private void sendTop(ICommandSender sender, String label, Map<String, Integer> counts) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort(Comparator.comparingInt((Map.Entry<String, Integer> e) -> e.getValue()).reversed());
        StringBuilder sb = new StringBuilder(label).append(": ");
        int limit = Math.min(6, list.size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i).getKey()).append("=").append(list.get(i).getValue());
        }
        if (limit == 0) sb.append("(none)");
        sender.sendMessage(new TextComponentString(sb.toString()));
    }
}
