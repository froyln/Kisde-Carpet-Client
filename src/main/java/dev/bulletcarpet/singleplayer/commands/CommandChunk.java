package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandChunk extends AbstractCommand {
    @Override
    public String getName() {
        return "chunk";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/chunk <info|load|unload> [chunkX chunkZ]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandChunk;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandChunk) {
            throw new CommandException("/chunk is disabled (/carpet commandChunk true)");
        }
        String sub = args.length >= 1 ? args[0].toLowerCase() : "info";
        BlockPos pos = sender.getCommandSourceBlockPos();
        int cx = args.length >= 3 ? parseInt(args[1]) : pos.getX() >> 4;
        int cz = args.length >= 3 ? parseInt(args[2]) : pos.getZ() >> 4;
        ServerWorld world = (ServerWorld) sender.getCommandSourceWorld();

        if ("load".equals(sub)) {
            world.getChunkSource().getGeneratedChunk(cx, cz);
            sender.sendMessage(new LiteralText(String.format("Loaded chunk (%d, %d)", cx, cz)));
            return;
        }
        if ("unload".equals(sub)) {
            WorldChunk chunk = world.getChunkSource().getLoadedChunk(cx, cz);
            if (chunk == null) {
                sender.sendMessage(new LiteralText(String.format("Chunk (%d, %d) is not loaded", cx, cz)));
                return;
            }
            world.getChunkSource().unloadChunk(chunk);
            sender.sendMessage(new LiteralText(String.format("Queued chunk (%d, %d) for unload", cx, cz)));
            return;
        }
        WorldChunk chunk = world.getChunkSource().getLoadedChunk(cx, cz);
        if (chunk == null) {
            sender.sendMessage(new LiteralText(String.format("Chunk (%d, %d) is NOT loaded", cx, cz)));
            return;
        }
        sender.sendMessage(new LiteralText(String.format(
                "Chunk (%d, %d) [dim %d]: populated=%s, inhabited=%d ticks, tileEntities=%d",
                cx, cz, world.dimension.getType().getId(),
                chunk.isTerrainPopulated(), chunk.getInhabitedTime(), chunk.getBlockEntities().size())));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandChunk) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, "info", "load", "unload");
        }
        return Collections.emptyList();
    }
}
