package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;

public class CommandColon extends AbstractCommand {
    @Override
    public String getName() {
        return "colon";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/colon <x1> <y1> <z1> <x2> <y2> <z2> <x> <y> <z> [maskMode] [cloneMode]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        boolean prevFill = SingleplayerCarpetSettings.fillUpdates;
        boolean prevTotal = SingleplayerCarpetSettings.totallyNoBlockUpdates;
        SingleplayerCarpetSettings.fillUpdates = false;
        SingleplayerCarpetSettings.totallyNoBlockUpdates = true;
        try {
            server.getCommandHandler().run(sender, "clone " + String.join(" ", args));
        } finally {
            SingleplayerCarpetSettings.fillUpdates = prevFill;
            SingleplayerCarpetSettings.totallyNoBlockUpdates = prevTotal;
        }
    }
}
