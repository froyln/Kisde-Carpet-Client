package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;

public class CommandZetBlock extends AbstractCommand {
    @Override
    public String getName() {
        return "zetblock";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/zetblock <x> <y> <z> <block> [data] [handling] [nbt]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        boolean prevTotal = SingleplayerCarpetSettings.totallyNoBlockUpdates;
        SingleplayerCarpetSettings.totallyNoBlockUpdates = true;
        try {
            server.getCommandHandler().run(sender, "setblock " + String.join(" ", args));
        } finally {
            SingleplayerCarpetSettings.totallyNoBlockUpdates = prevTotal;
        }
    }
}
