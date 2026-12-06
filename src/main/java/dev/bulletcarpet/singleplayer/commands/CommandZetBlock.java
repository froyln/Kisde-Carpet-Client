package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

public class CommandZetBlock extends CommandBase {
    @Override
    public String getName() {
        return "zetblock";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/zetblock <x> <y> <z> <block> [data] [handling] [nbt]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        boolean prevTotal = SingleplayerCarpetSettings.totallyNoBlockUpdates;
        SingleplayerCarpetSettings.totallyNoBlockUpdates = true;
        try {
            server.getCommandManager().executeCommand(sender, "setblock " + String.join(" ", args));
        } finally {
            SingleplayerCarpetSettings.totallyNoBlockUpdates = prevTotal;
        }
    }
}
