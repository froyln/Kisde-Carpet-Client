package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

public class CommandLoadedChunks extends CommandBase {
    @Override
    public String getName() {
        return "loadedchunks";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/loadedchunks";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandLoadedChunks;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLoadedChunks) {
            throw new CommandException("/loadedchunks is disabled (/carpet commandLoadedChunks true)");
        }
        int total = 0;
        for (WorldServer world : server.worlds) {
            if (world == null) {
                continue;
            }
            int loaded = world.getChunkProvider().getLoadedChunkCount();
            total += loaded;
            sender.sendMessage(new TextComponentString(String.format(
                    "Dimension %d (%s): %d loaded chunks",
                    world.provider.getDimensionType().getId(), world.provider.getDimensionType().getName(), loaded)));
        }
        sender.sendMessage(new TextComponentString("Total loaded chunks: " + total));
    }
}
