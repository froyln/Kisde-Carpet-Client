package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;

public class CommandLoadedChunks extends AbstractCommand {
    @Override
    public String getName() {
        return "loadedchunks";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/loadedchunks";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandLoadedChunks;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLoadedChunks) {
            throw new CommandException("/loadedchunks is disabled (/carpet commandLoadedChunks true)");
        }
        int total = 0;
        for (ServerWorld world : server.worlds) {
            if (world == null) {
                continue;
            }
            int loaded = world.getChunkSource().size();
            total += loaded;
            sender.sendMessage(new LiteralText(String.format(
                    "Dimension %d (%s): %d loaded chunks",
                    world.dimension.getType().getId(), world.dimension.getType().getKey(), loaded)));
        }
        sender.sendMessage(new LiteralText("Total loaded chunks: " + total));
    }
}
