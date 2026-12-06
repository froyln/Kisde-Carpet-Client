package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandAutosave extends CommandBase {
    @Override
    public String getName() {
        return "autosave";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/autosave";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandAutosave;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandAutosave) {
            throw new CommandException("/autosave is disabled (/carpet commandAutosave true)");
        }
        int tick = server.getTickCounter();
        int sinceLast = tick % 900;
        int untilNext = 900 - sinceLast;
        sender.sendMessage(new TextComponentString(String.format(
                "Autosave: %d ticks since last, %d ticks (%.1fs) until next",
                sinceLast, untilNext, untilNext / 20.0D)));
    }
}
