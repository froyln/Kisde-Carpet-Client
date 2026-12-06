package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

public class CommandColon extends CommandBase {
    @Override
    public String getName() {
        return "colon";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/colon <x1> <y1> <z1> <x2> <y2> <z2> <x> <y> <z> [maskMode] [cloneMode]";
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
            server.getCommandManager().executeCommand(sender, "clone " + String.join(" ", args));
        } finally {
            SingleplayerCarpetSettings.fillUpdates = prevFill;
            SingleplayerCarpetSettings.totallyNoBlockUpdates = prevTotal;
        }
    }
}
