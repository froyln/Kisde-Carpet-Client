package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.GameMode;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CommandCameraMode extends AbstractCommand {
    private static final class SavedLocation {
        final int dimension;
        final double x, y, z;
        final float yaw, pitch;

        SavedLocation(ServerPlayerEntity player) {
            this.dimension = player.dimension;
            this.x = player.x;
            this.y = player.y;
            this.z = player.z;
            this.yaw = player.yaw;
            this.pitch = player.pitch;
        }
    }

    private static final Map<UUID, SavedLocation> SAVED = new HashMap<>();

    private final String name;
    private final GameMode targetMode;
    private final boolean isSpectatorShortcut;

    public CommandCameraMode(String name, GameMode targetMode, boolean isSpectatorShortcut) {
        this.name = name;
        this.targetMode = targetMode;
        this.isSpectatorShortcut = isSpectatorShortcut;
    }

    public static void clear() {
        SAVED.clear();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/" + name;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandCameramode;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!canUse(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        ServerPlayerEntity player = asPlayer(sender);
        if (isSpectatorShortcut) {
            if (SingleplayerCarpetSettings.cameraModeSurvivalRestrictions
                    && player.interactionManager.getGameMode() == GameMode.SURVIVAL
                    && (player.isOnFire() || player.fallDistance > 0.0F || player.isInLava() || !player.onGround)) {
                throw new CommandException("Cannot enter camera mode while in danger or airborne");
            }
            if (SingleplayerCarpetSettings.cameraModeRestoreLocation && !player.isSpectator()) {
                SAVED.put(player.getUuid(), new SavedLocation(player));
            }
            player.setGameMode(targetMode);
            player.fallDistance = 0.0F;
        } else {
            player.setGameMode(targetMode);
            player.fallDistance = 0.0F;
            SavedLocation saved = SAVED.remove(player.getUuid());
            if (saved != null && SingleplayerCarpetSettings.cameraModeRestoreLocation) {
                SingleplayerMixinState.teleportPlayerToPosition(
                        server, player, saved.dimension, saved.x, saved.y, saved.z, saved.yaw, saved.pitch);
            }
        }
    }
}
