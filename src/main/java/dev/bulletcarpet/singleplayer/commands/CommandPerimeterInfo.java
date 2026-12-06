package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EntityLiving;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandPerimeterInfo extends CommandBase {
    @Override
    public String getName() {
        return "perimeterinfo";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/perimeterinfo [x y z]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandPerimeterInfo;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandPerimeterInfo) {
            throw new CommandException("/perimeterinfo is disabled (/carpet commandPerimeterInfo true)");
        }
        BlockPos center = args.length >= 3 ? parseBlockPos(sender, args, 0, false) : sender.getPosition();
        World world = sender.getEntityWorld();
        int spawnable = 0;
        BlockPos sample = null;
        int radius = 128;
        int r2 = radius * radius;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int h2 = dx * dx + dz * dz;
                if (h2 > r2) continue;
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                if (!world.isBlockLoaded(pos.setPos(x, 64, z))) continue;
                int maxDy = (int) Math.sqrt(r2 - h2);
                int minY = Math.max(1, center.getY() - maxDy);
                int maxY = Math.min(254, center.getY() + maxDy);
                for (int y = minY; y <= maxY; y++) {
                    pos.setPos(x, y, z);
                    if (WorldEntitySpawner.canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType.ON_GROUND, world, pos)) {
                        spawnable++;
                        if (sample == null) {
                            sample = pos.toImmutable();
                        }
                    }
                }
            }
        }
        sender.sendMessage(new TextComponentString(String.format(
                "Perimeter scan around (%d, %d, %d): %d spawnable ground spots%s",
                center.getX(), center.getY(), center.getZ(), spawnable,
                sample != null ? String.format(" (e.g. %d, %d, %d)", sample.getX(), sample.getY(), sample.getZ()) : "")));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandPerimeterInfo) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return getTabCompletionCoordinate(args, 0, targetPos);
        }
        return Collections.emptyList();
    }
}
