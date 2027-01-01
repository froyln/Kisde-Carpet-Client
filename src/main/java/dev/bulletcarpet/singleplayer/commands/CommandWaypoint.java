package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommandWaypoint extends AbstractCommand {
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
    public String getUsage(CommandSource sender) {
        return "/waypoint <add <name>|remove <name>|list|tp <name>>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandWaypoint;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandWaypoint) {
            throw new CommandException("/waypoint is disabled (/carpet commandWaypoint true)");
        }
        if (args.length == 0 || "list".equalsIgnoreCase(args[0])) {
            if (WAYPOINTS.isEmpty()) {
                sender.sendMessage(new LiteralText("No waypoints saved."));
                return;
            }
            sender.sendMessage(new LiteralText("Waypoints:"));
            for (Waypoint wp : WAYPOINTS.values()) {
                sender.sendMessage(new LiteralText(String.format(
                        " - %s: dim %d (%.1f, %.1f, %.1f)", wp.name, wp.dimension, wp.x, wp.y, wp.z)));
            }
            return;
        }
        if ("add".equalsIgnoreCase(args[0]) && args.length == 2) {
            ServerPlayerEntity player = asPlayer(sender);
            Waypoint wp = new Waypoint(args[1], player.dimension, player.x, player.y, player.z,
                    player.yaw, player.pitch);
            WAYPOINTS.put(args[1], wp);
            sender.sendMessage(new LiteralText(String.format(
                    "Added waypoint %s at (%.1f, %.1f, %.1f) in dim %d",
                    wp.name, wp.x, wp.y, wp.z, wp.dimension)));
            return;
        }
        if ("remove".equalsIgnoreCase(args[0]) && args.length == 2) {
            if (WAYPOINTS.remove(args[1]) == null) {
                throw new CommandException("Unknown waypoint: " + args[1]);
            }
            sender.sendMessage(new LiteralText("Removed waypoint " + args[1]));
            return;
        }
        if ("tp".equalsIgnoreCase(args[0]) && args.length == 2) {
            ServerPlayerEntity player = asPlayer(sender);
            Waypoint wp = WAYPOINTS.get(args[1]);
            if (wp == null) {
                throw new CommandException("Unknown waypoint: " + args[1]);
            }
            SingleplayerMixinState.teleportPlayerToPosition(
                    server, player, wp.dimension, wp.x, wp.y, wp.z, wp.yaw, wp.pitch);
            sender.sendMessage(new LiteralText("Teleported to waypoint " + wp.name));
            return;
        }
        throw new IncorrectUsageException(getUsage(sender));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandWaypoint) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, "add", "remove", "list", "tp");
        }
        if (args.length == 2 && ("remove".equalsIgnoreCase(args[0]) || "tp".equalsIgnoreCase(args[0]))) {
            return suggestMatching(args, new ArrayList<>(WAYPOINTS.keySet()));
        }
        return Collections.emptyList();
    }
}
