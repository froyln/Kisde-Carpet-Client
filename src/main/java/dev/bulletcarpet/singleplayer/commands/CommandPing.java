package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandPing extends CommandBase {
    @Override
    public String getName() {
        return "ping";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/ping";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandPing;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandPing) {
            throw new CommandException("/ping is disabled (/carpet commandPing true)");
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        sender.sendMessage(new TextComponentString("Your ping is: " + player.ping + " ms"));
    }
}
