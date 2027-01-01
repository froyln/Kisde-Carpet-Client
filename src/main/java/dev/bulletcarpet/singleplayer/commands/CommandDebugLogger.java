package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.LifeTimeTrackerHelper;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;

public class CommandDebugLogger extends AbstractCommand {
    @Override
    public String getName() {
        return "debuglogger";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/debuglogger";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        sender.sendMessage(new LiteralText(String.format(
                "Debug loggers | TickRate=%.1f TPS (frozen=%s, warpLeft=%d) | LifeTime tracking=%s (%d entity types)",
                TickSpeedHelper.tickrate,
                TickSpeedHelper.isPaused,
                TickSpeedHelper.getWarpTicksRemaining(),
                LifeTimeTrackerHelper.isTracking(),
                LifeTimeTrackerHelper.getStats().size())));
    }
}
