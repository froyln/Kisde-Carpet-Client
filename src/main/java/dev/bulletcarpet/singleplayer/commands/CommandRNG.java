package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class CommandRNG extends CommandBase {
    @Override
    public String getName() {
        return "rng";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/rng [seed]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandRNG;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandRNG) {
            throw new CommandException("/rng is disabled (/carpet commandRNG true)");
        }
        World world = sender.getEntityWorld();
        sender.sendMessage(new TextComponentString(String.format(
                "World seed: %d | GameTime: %d | WorldTime: %d",
                world.getSeed(), world.getTotalWorldTime(), world.getWorldTime())));
    }
}
