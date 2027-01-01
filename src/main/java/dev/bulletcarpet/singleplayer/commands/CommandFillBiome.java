package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CommandFillBiome extends AbstractCommand {
    @Override
    public String getName() {
        return "fillbiome";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/fillbiome <x1> <z1> <x2> <z2> <biome>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandFillBiome && super.canUse(server, sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandFillBiome) {
            throw new CommandException("/fillbiome is disabled (/carpet commandFillBiome true)");
        }
        if (args.length != 5) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        BlockPos origin = sender.getCommandSourceBlockPos();
        int x1 = (int) Math.floor(parseTeleportCoordinate(origin.getX(), args[0], true).getCoordinate());
        int z1 = (int) Math.floor(parseTeleportCoordinate(origin.getZ(), args[1], true).getCoordinate());
        int x2 = (int) Math.floor(parseTeleportCoordinate(origin.getX(), args[2], true).getCoordinate());
        int z2 = (int) Math.floor(parseTeleportCoordinate(origin.getZ(), args[3], true).getCoordinate());
        Biome biome = Biome.REGISTRY.get(new Identifier(args[4]));
        if (biome == null) {
            throw new CommandException("Unknown biome: " + args[4]);
        }
        byte biomeId = (byte) Biome.getId(biome);
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);
        long columns = (long) (maxX - minX + 1) * (long) (maxZ - minZ + 1);
        if (columns > SingleplayerCarpetSettings.fillLimit) {
            throw new CommandException("Too many columns (" + columns + " > " + SingleplayerCarpetSettings.fillLimit + ")");
        }
        World world = sender.getCommandSourceWorld();
        Set<WorldChunk> touchedChunks = new LinkedHashSet<>();
        int changed = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                WorldChunk chunk = world.getChunkAt(x >> 4, z >> 4);
                byte[] biomes = chunk.getBiomes();
                biomes[((z & 15) << 4) | (x & 15)] = biomeId;
                chunk.markDirty();
                touchedChunks.add(chunk);
                changed++;
            }
        }
        if (world instanceof ServerWorld) {
            ServerWorld ws = (ServerWorld) world;
            for (WorldChunk chunk : touchedChunks) {
                ChunkHolder entry = ws.getChunkMap().getChunk(chunk.chunkX, chunk.chunkZ);
                if (entry != null) {
                    entry.sendPacket(new WorldChunkS2CPacket(chunk, 65535));
                }
            }
        }
        sender.sendMessage(new LiteralText(String.format(
                "Changed %d columns to biome %s",
                changed, Biome.REGISTRY.getKey(biome))));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandFillBiome) {
            return Collections.emptyList();
        }
        if (args.length == 5) {
            List<String> names = new ArrayList<>();
            for (Identifier rl : Biome.REGISTRY.keySet()) {
                names.add(rl.toString());
            }
            return suggestMatching(args, names);
        }
        return Collections.emptyList();
    }
}
