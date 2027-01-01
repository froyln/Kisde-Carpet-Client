package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public class CommandRepopulate extends AbstractCommand {
    @Override
    public String getName() {
        return "repopulate";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/repopulate [chunkX chunkZ]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandRepopulate && super.canUse(server, sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandRepopulate) {
            throw new CommandException("/repopulate is disabled (/carpet commandRepopulate true)");
        }
        BlockPos pos = sender.getCommandSourceBlockPos();
        int cx = args.length >= 2 ? parseInt(args[0]) : pos.getX() >> 4;
        int cz = args.length >= 2 ? parseInt(args[1]) : pos.getZ() >> 4;
        ServerWorld world = (ServerWorld) sender.getCommandSourceWorld();
        WorldChunk chunk = world.getChunkAt(cx, cz);
        chunk.setTerrainPopulated(false);
        chunk.populate(world.getChunkSource(),
                ((dev.bulletcarpet.mixin.singleplayer.ChunkProviderServerAccessor) world.getChunkSource()).kisde$getChunkGenerator());
        chunk.markDirty();
        ChunkHolder entry = world.getChunkMap().getChunk(cx, cz);
        if (entry != null) {
            entry.sendPacket(new WorldChunkS2CPacket(chunk, 65535));
        }
        sender.sendMessage(new LiteralText(String.format("Repopulated chunk (%d, %d).", cx, cz)));
    }
}
