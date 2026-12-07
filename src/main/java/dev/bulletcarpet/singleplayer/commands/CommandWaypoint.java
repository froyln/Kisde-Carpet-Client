package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommandWaypoint extends CommandBase {
    private static final class Waypoint {
        final String name;
        final int dimension;
        final double x, y, z;
        final float yaw, pitch;

        Waypoint(String name, int dimension, double x, double y, double z, float yaw, float pitch) {
            this.name = name;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }

    private static final Map<String, Waypoint> WAYPOINTS = new LinkedHashMap<>();

    public static void clear() {
        WAYPOINTS.clear();
    }

    @Override
    public String getName() {
        return "waypoint";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/waypoint <add <name>|remove <name>|list|tp <name>>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandWaypoint;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandWaypoint) {
            throw new CommandException("/waypoint is disabled (/carpet commandWaypoint true)");
        }
        if (args.length == 0 || "list".equalsIgnoreCase(args[0])) {
            if (WAYPOINTS.isEmpty()) {
                sender.sendMessage(new TextComponentString("No waypoints saved."));
                return;
            }
            sender.sendMessage(new TextComponentString("Waypoints:"));
            for (Waypoint wp : WAYPOINTS.values()) {
                sender.sendMessage(new TextComponentString(String.format(
                        " - %s: dim %d (%.1f, %.1f, %.1f)", wp.name, wp.dimension, wp.x, wp.y, wp.z)));
            }
            return;
        }
        if ("add".equalsIgnoreCase(args[0]) && args.length == 2) {
            EntityPlayerMP player = getCommandSenderAsPlayer(sender);
            Waypoint wp = new Waypoint(args[1], player.dimension, player.posX, player.posY, player.posZ,
                    player.rotationYaw, player.rotationPitch);
            WAYPOINTS.put(args[1], wp);
            sender.sendMessage(new TextComponentString(String.format(
                    "Added waypoint %s at (%.1f, %.1f, %.1f) in dim %d",
                    wp.name, wp.x, wp.y, wp.z, wp.dimension)));
            return;
        }
        if ("remove".equalsIgnoreCase(args[0]) && args.length == 2) {
            if (WAYPOINTS.remove(args[1]) == null) {
                throw new CommandException("Unknown waypoint: " + args[1]);
            }
            sender.sendMessage(new TextComponentString("Removed waypoint " + args[1]));
            return;
        }
        if ("tp".equalsIgnoreCase(args[0]) && args.length == 2) {
            EntityPlayerMP player = getCommandSenderAsPlayer(sender);
            Waypoint wp = WAYPOINTS.get(args[1]);
            if (wp == null) {
                throw new CommandException("Unknown waypoint: " + args[1]);
            }
            SingleplayerMixinState.teleportPlayerToPosition(
                    server, player, wp.dimension, wp.x, wp.y, wp.z, wp.yaw, wp.pitch);
            sender.sendMessage(new TextComponentString("Teleported to waypoint " + wp.name));
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandWaypoint) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "add", "remove", "list", "tp");
        }
        if (args.length == 2 && ("remove".equalsIgnoreCase(args[0]) || "tp".equalsIgnoreCase(args[0]))) {
            return getListOfStringsMatchingLastWord(args, new ArrayList<>(WAYPOINTS.keySet()));
        }
        return Collections.emptyList();
    }
}
