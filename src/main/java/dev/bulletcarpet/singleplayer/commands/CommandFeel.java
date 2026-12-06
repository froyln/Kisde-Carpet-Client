package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

public class CommandFeel extends CommandBase {
    @Override
    public String getName() {
        return "feel";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/feel <x1> <y1> <z1> <x2> <y2> <z2> <block> [data] [mode]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        boolean prevFill = SingleplayerCarpetSettings.fillUpdates;
        boolean prevTotal = SingleplayerCarpetSettings.totallyNoBlockUpdates;
        SingleplayerCarpetSettings.fillUpdates = false;
        SingleplayerCarpetSettings.totallyNoBlockUpdates = true;
        try {
            server.getCommandManager().executeCommand(sender, "fill " + String.join(" ", args));
        } finally {
            SingleplayerCarpetSettings.fillUpdates = prevFill;
            SingleplayerCarpetSettings.totallyNoBlockUpdates = prevTotal;
        }
    }
}
