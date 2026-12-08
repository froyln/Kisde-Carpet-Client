package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CommandFillBiome extends CommandBase {
    @Override
    public String getName() {
        return "fillbiome";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/fillbiome <x1> <z1> <x2> <z2> <biome>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandFillBiome && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandFillBiome) {
            throw new CommandException("/fillbiome is disabled (/carpet commandFillBiome true)");
        }
        if (args.length != 5) {
            throw new WrongUsageException(getUsage(sender));
        }
        BlockPos origin = sender.getPosition();
        int x1 = (int) Math.floor(parseCoordinate(origin.getX(), args[0], true).getResult());
        int z1 = (int) Math.floor(parseCoordinate(origin.getZ(), args[1], true).getResult());
        int x2 = (int) Math.floor(parseCoordinate(origin.getX(), args[2], true).getResult());
        int z2 = (int) Math.floor(parseCoordinate(origin.getZ(), args[3], true).getResult());
        Biome biome = Biome.REGISTRY.getObject(new ResourceLocation(args[4]));
        if (biome == null) {
            throw new CommandException("Unknown biome: " + args[4]);
        }
        byte biomeId = (byte) Biome.getIdForBiome(biome);
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);
        long columns = (long) (maxX - minX + 1) * (long) (maxZ - minZ + 1);
        if (columns > SingleplayerCarpetSettings.fillLimit) {
            throw new CommandException("Too many columns (" + columns + " > " + SingleplayerCarpetSettings.fillLimit + ")");
        }
        World world = sender.getEntityWorld();
        Set<Chunk> touchedChunks = new LinkedHashSet<>();
        int changed = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                Chunk chunk = world.getChunk(x >> 4, z >> 4);
                byte[] biomes = chunk.getBiomeArray();
                biomes[((z & 15) << 4) | (x & 15)] = biomeId;
                chunk.markDirty();
                touchedChunks.add(chunk);
                changed++;
            }
        }
        if (world instanceof WorldServer) {
            WorldServer ws = (WorldServer) world;
            for (Chunk chunk : touchedChunks) {
                PlayerChunkMapEntry entry = ws.getPlayerChunkMap().getEntry(chunk.x, chunk.z);
                if (entry != null) {
                    entry.sendPacket(new SPacketChunkData(chunk, 65535));
                }
            }
        }
        sender.sendMessage(new TextComponentString(String.format(
                "Changed %d columns to biome %s",
                changed, Biome.REGISTRY.getNameForObject(biome))));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandFillBiome) {
            return Collections.emptyList();
        }
        if (args.length == 5) {
            List<String> names = new ArrayList<>();
            for (ResourceLocation rl : Biome.REGISTRY.getKeys()) {
                names.add(rl.toString());
            }
            return getListOfStringsMatchingLastWord(args, names);
        }
        return Collections.emptyList();
    }
}
