package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.world.World;

public class CommandRNG extends AbstractCommand {
    @Override
    public String getName() {
        return "rng";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/rng [seed]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandRNG;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandRNG) {
            throw new CommandException("/rng is disabled (/carpet commandRNG true)");
        }
        World world = sender.getCommandSourceWorld();
        sender.sendMessage(new LiteralText(String.format(
                "World seed: %d | GameTime: %d | WorldTime: %d",
                world.getSeed(), world.getTime(), world.getTimeOfDay())));
    }
}
