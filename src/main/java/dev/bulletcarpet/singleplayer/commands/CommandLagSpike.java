package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandLagSpike extends CommandBase {
    @Override
    public String getName() {
        return "lagspike";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/lagspike <milliseconds>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandLagspike && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLagspike) {
            throw new CommandException("/lagspike is disabled (/carpet commandLagspike true)");
        }
        if (args.length != 1) {
            throw new WrongUsageException(getUsage(sender));
        }
        int ms = parseInt(args[0], 1, 10000);
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        sender.sendMessage(new TextComponentString("Induced " + ms + " ms lag spike."));
    }
}
