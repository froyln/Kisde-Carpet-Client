package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.LifeTimeTrackerHelper;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandDebugLogger extends CommandBase {
    @Override
    public String getName() {
        return "debuglogger";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/debuglogger";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        sender.sendMessage(new TextComponentString(String.format(
                "Debug loggers | TickRate=%.1f TPS (frozen=%s, warpLeft=%d) | LifeTime tracking=%s (%d entity types)",
                TickSpeedHelper.tickrate,
                TickSpeedHelper.isPaused,
                TickSpeedHelper.getWarpTicksRemaining(),
                LifeTimeTrackerHelper.isTracking(),
                LifeTimeTrackerHelper.getStats().size())));
    }
}
