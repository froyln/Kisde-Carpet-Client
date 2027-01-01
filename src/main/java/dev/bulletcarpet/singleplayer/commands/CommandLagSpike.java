package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;

public class CommandLagSpike extends AbstractCommand {
    @Override
    public String getName() {
        return "lagspike";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/lagspike <milliseconds>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandLagspike && super.canUse(server, sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLagspike) {
            throw new CommandException("/lagspike is disabled (/carpet commandLagspike true)");
        }
        if (args.length != 1) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        int ms = parseInt(args[0], 1, 10000);
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        sender.sendMessage(new LiteralText("Induced " + ms + " ms lag spike."));
    }
}
