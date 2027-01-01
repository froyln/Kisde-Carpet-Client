package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;

public class CommandPing extends AbstractCommand {
    @Override
    public String getName() {
        return "ping";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/ping";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandPing;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandPing) {
            throw new CommandException("/ping is disabled (/carpet commandPing true)");
        }
        ServerPlayerEntity player = asPlayer(sender);
        sender.sendMessage(new LiteralText("Your ping is: " + player.ping + " ms"));
    }
}
