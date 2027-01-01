package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class CommandEnderchest extends AbstractCommand {
    @Override
    public String getName() {
        return "enderchest";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/enderchest";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandEnderchest;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandEnderchest) {
            throw new CommandException("/enderchest is disabled (/carpet commandEnderchest true)");
        }
        ServerPlayerEntity player = asPlayer(sender);
        player.openChestMenu(player.getEnderChestInventory());
    }
}
