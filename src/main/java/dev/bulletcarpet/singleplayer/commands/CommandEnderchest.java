package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class CommandEnderchest extends CommandBase {
    @Override
    public String getName() {
        return "enderchest";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/enderchest";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandEnderchest;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandEnderchest) {
            throw new CommandException("/enderchest is disabled (/carpet commandEnderchest true)");
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        player.displayGUIChest(player.getInventoryEnderChest());
    }
}
