package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandTick extends CommandBase {
    @Override
    public String getName() {
        return "tick";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/tick <rate [tps]|freeze|step [ticks]|warp [ticks]|status>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandTick;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandTick) {
            throw new CommandException("/tick is disabled (/carpet commandTick true)");
        }
        if (args.length == 0 || "status".equalsIgnoreCase(args[0])) {
            sender.sendMessage(new TextComponentString(String.format(
                    "Tick rate: %.2f TPS (%d mspt) | Frozen: %s | Warping: %s (%d left)",
                    TickSpeedHelper.tickrate,
                    TickSpeedHelper.mspt,
                    TickSpeedHelper.isPaused,
                    TickSpeedHelper.isWarping(),
                    TickSpeedHelper.getWarpTicksRemaining())));
            return;
        }
        if ("rate".equalsIgnoreCase(args[0])) {
            if (args.length == 1) {
                sender.sendMessage(new TextComponentString(String.format(
                        "Current tick rate is %.2f TPS (%d mspt)",
                        TickSpeedHelper.tickrate, TickSpeedHelper.mspt)));
                return;
            }
            float rate = (float) parseDouble(args[1], 0.01D, 1000.0D);
            TickSpeedHelper.setTickRate(rate);
            sender.sendMessage(new TextComponentString(String.format(
                    "Tick rate set to %.2f TPS (%d mspt)",
                    TickSpeedHelper.tickrate, TickSpeedHelper.mspt)));
            return;
        }
        if ("freeze".equalsIgnoreCase(args[0])) {
            boolean frozen = TickSpeedHelper.toggleFreeze();
            sender.sendMessage(new TextComponentString(frozen ? "Game is frozen" : "Game runs normally"));
            return;
        }
        if ("step".equalsIgnoreCase(args[0])) {
            int ticks = args.length >= 2 ? parseInt(args[1], 1, 72000) : 1;
            TickSpeedHelper.step(ticks);
            sender.sendMessage(new TextComponentString("Stepping " + ticks + " tick(s)..."));
            return;
        }
        if ("warp".equalsIgnoreCase(args[0])) {
            long ticks = args.length >= 2 ? parseLong(args[1], 0L, 4000000L) : 0L;
            String msg = TickSpeedHelper.startWarp(ticks, sender);
            sender.sendMessage(new TextComponentString(msg));
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandTick) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "rate", "freeze", "step", "warp", "status");
        }
        if (args.length == 2) {
            if ("rate".equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, "20", "10", "5", "40", "100");
            }
            if ("step".equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, "1", "20", "100");
            }
            if ("warp".equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, "0", "1000", "24000", "72000");
            }
        }
        return Collections.emptyList();
    }
}
