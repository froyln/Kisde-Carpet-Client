package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;

public class CommandTicktimes extends AbstractCommand {
    @Override
    public String getName() {
        return "ticktimes";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/ticktimes";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandTicktimes;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandTicktimes) {
            throw new CommandException("/ticktimes is disabled (/carpet commandTicktimes true)");
        }
        long[] times = server.averageTickTimes;
        long sum = 0L;
        long max = 0L;
        for (long t : times) {
            sum += t;
            if (t > max) {
                max = t;
            }
        }
        double avgMspt = (sum / (double) Math.max(1, times.length)) * 1.0E-6D;
        double maxMspt = max * 1.0E-6D;
        double tps = Math.min(TickSpeedHelper.tickrate, 1000.0D / Math.max(1.0D, avgMspt));
        sender.sendMessage(new LiteralText(String.format(
                "Server Tick Times (last %d ticks): avg=%.2f mspt, max=%.2f mspt, TPS=%.2f",
                times.length, avgMspt, maxMspt, tps)));
    }
}
