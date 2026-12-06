package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandChunk extends CommandBase {
    @Override
    public String getName() {
        return "chunk";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/chunk <info|load|unload> [chunkX chunkZ]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandChunk;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandChunk) {
            throw new CommandException("/chunk is disabled (/carpet commandChunk true)");
        }
        String sub = args.length >= 1 ? args[0].toLowerCase() : "info";
        BlockPos pos = sender.getPosition();
        int cx = args.length >= 3 ? parseInt(args[1]) : pos.getX() >> 4;
        int cz = args.length >= 3 ? parseInt(args[2]) : pos.getZ() >> 4;
        WorldServer world = (WorldServer) sender.getEntityWorld();

        if ("load".equals(sub)) {
            world.getChunkProvider().loadChunk(cx, cz);
            sender.sendMessage(new TextComponentString(String.format("Loaded chunk (%d, %d)", cx, cz)));
            return;
        }
        if ("unload".equals(sub)) {
            Chunk chunk = world.getChunkProvider().getLoadedChunk(cx, cz);
            if (chunk == null) {
                sender.sendMessage(new TextComponentString(String.format("Chunk (%d, %d) is not loaded", cx, cz)));
                return;
            }
            world.getChunkProvider().queueUnload(chunk);
            sender.sendMessage(new TextComponentString(String.format("Queued chunk (%d, %d) for unload", cx, cz)));
            return;
        }
        Chunk chunk = world.getChunkProvider().getLoadedChunk(cx, cz);
        if (chunk == null) {
            sender.sendMessage(new TextComponentString(String.format("Chunk (%d, %d) is NOT loaded", cx, cz)));
            return;
        }
        sender.sendMessage(new TextComponentString(String.format(
                "Chunk (%d, %d) [dim %d]: populated=%s, inhabited=%d ticks, tileEntities=%d",
                cx, cz, world.provider.getDimensionType().getId(),
                chunk.isTerrainPopulated(), chunk.getInhabitedTime(), chunk.getTileEntityMap().size())));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandChunk) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "info", "load", "unload");
        }
        return Collections.emptyList();
    }
}
