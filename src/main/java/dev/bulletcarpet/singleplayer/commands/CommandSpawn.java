package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.MobcapHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandSpawn extends CommandBase {
    @Override
    public String getName() {
        return "spawn";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/spawn [mobcaps|entities]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandSpawn;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandSpawn) {
            throw new CommandException("/spawn is disabled (/carpet commandSpawn true)");
        }
        WorldServer world = (WorldServer) sender.getEntityWorld();
        int chunks = MobcapHelper.countEligibleSpawningChunks(world);
        if (args.length == 0 || "mobcaps".equalsIgnoreCase(args[0])) {
            sender.sendMessage(new TextComponentString(String.format(
                    "Mobcaps in dim %d (%d eligible spawning chunks):", world.provider.getDimensionType().getId(), chunks)));
            for (EnumCreatureType type : EnumCreatureType.values()) {
                int count = world.countEntities(type.getCreatureClass());
                int cap = MobcapHelper.getMobcap(type, chunks);
                sender.sendMessage(new TextComponentString(String.format(
                        " - %s: %d / %d", type.name().toLowerCase(), count, cap)));
            }
            return;
        }
        if ("entities".equalsIgnoreCase(args[0])) {
            sender.sendMessage(new TextComponentString(String.format(
                    "Loaded entities in dim %d: %d total, %d tile entities, %d players",
                    world.provider.getDimensionType().getId(),
                    world.loadedEntityList.size(),
                    world.loadedTileEntityList.size(),
                    world.playerEntities.size())));
            return;
        }
        sender.sendMessage(new TextComponentString("Usage: " + getUsage(sender)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandSpawn) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "mobcaps", "entities");
        }
        return Collections.emptyList();
    }
}
