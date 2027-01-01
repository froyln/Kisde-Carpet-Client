package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;

public class CommandAutosave extends AbstractCommand {
    @Override
    public String getName() {
        return "autosave";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/autosave";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandAutosave;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandAutosave) {
            throw new CommandException("/autosave is disabled (/carpet commandAutosave true)");
        }
        int tick = server.getTicks();
        int sinceLast = tick % 900;
        int untilNext = 900 - sinceLast;
        sender.sendMessage(new LiteralText(String.format(
                "Autosave: %d ticks since last, %d ticks (%.1fs) until next",
                sinceLast, untilNext, untilNext / 20.0D)));
    }
}
