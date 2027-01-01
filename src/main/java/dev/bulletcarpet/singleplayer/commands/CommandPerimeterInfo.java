package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandPerimeterInfo extends AbstractCommand {
    @Override
    public String getName() {
        return "perimeterinfo";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/perimeterinfo [x y z]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandPerimeterInfo;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandPerimeterInfo) {
            throw new CommandException("/perimeterinfo is disabled (/carpet commandPerimeterInfo true)");
        }
        BlockPos center = args.length >= 3 ? parseBlockPos(sender, args, 0, false) : sender.getCommandSourceBlockPos();
        World world = sender.getCommandSourceWorld();
        int spawnable = 0;
        BlockPos sample = null;
        int radius = 128;
        int r2 = radius * radius;
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int h2 = dx * dx + dz * dz;
                if (h2 > r2) continue;
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                if (!world.isChunkLoaded(pos.set(x, 64, z))) continue;
                int maxDy = (int) Math.sqrt(r2 - h2);
                int minY = Math.max(1, center.getY() - maxDy);
                int maxY = Math.min(254, center.getY() + maxDy);
                for (int y = minY; y <= maxY; y++) {
                    pos.set(x, y, z);
                    if (NaturalSpawner.isValidSpawnPos(MobEntity.SpawnEnvironment.ON_GROUND, world, pos)) {
                        spawnable++;
                        if (sample == null) {
                            sample = pos.immutable();
                        }
                    }
                }
            }
        }
        sender.sendMessage(new LiteralText(String.format(
                "Perimeter scan around (%d, %d, %d): %d spawnable ground spots%s",
                center.getX(), center.getY(), center.getZ(), spawnable,
                sample != null ? String.format(" (e.g. %d, %d, %d)", sample.getX(), sample.getY(), sample.getZ()) : "")));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandPerimeterInfo) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return suggestCoordinate(args, 0, targetPos);
        }
        return Collections.emptyList();
    }
}
