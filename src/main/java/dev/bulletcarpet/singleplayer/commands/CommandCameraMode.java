package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CommandCameraMode extends CommandBase {
    private static final class SavedLocation {
        final int dimension;
        final double x, y, z;
        final float yaw, pitch;

        SavedLocation(EntityPlayerMP player) {
            this.dimension = player.dimension;
            this.x = player.posX;
            this.y = player.posY;
            this.z = player.posZ;
            this.yaw = player.rotationYaw;
            this.pitch = player.rotationPitch;
        }
    }

    private static final Map<UUID, SavedLocation> SAVED = new HashMap<>();

    private final String name;
    private final GameType targetMode;
    private final boolean isSpectatorShortcut;

    public CommandCameraMode(String name, GameType targetMode, boolean isSpectatorShortcut) {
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
    public String getUsage(ICommandSender sender) {
        return "/" + name;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        if (SingleplayerCarpetSettings.commandCameramode) {
            return true;
        }
        return isSpectatorShortcut ? SingleplayerCarpetSettings.commandGMC : SingleplayerCarpetSettings.commandGMS;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!checkPermission(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if (isSpectatorShortcut) {
            if (SingleplayerCarpetSettings.cameraModeSurvivalRestrictions
                    && player.interactionManager.getGameType() == GameType.SURVIVAL
                    && (player.isBurning() || player.fallDistance > 0.0F || player.isInLava() || !player.onGround)) {
                throw new CommandException("Cannot enter camera mode while in danger or airborne");
            }
            if (SingleplayerCarpetSettings.cameraModeRestoreLocation && !player.isSpectator()) {
                SAVED.put(player.getUniqueID(), new SavedLocation(player));
            }
            player.setGameType(targetMode);
            player.fallDistance = 0.0F;
        } else {
            player.setGameType(targetMode);
            player.fallDistance = 0.0F;
            SavedLocation saved = SAVED.remove(player.getUniqueID());
            if (saved != null && SingleplayerCarpetSettings.cameraModeRestoreLocation) {
                if (player.dimension != saved.dimension) {
                    player.changeDimension(saved.dimension);
                }
                player.connection.setPlayerLocation(saved.x, saved.y, saved.z, saved.yaw, saved.pitch);
            }
        }
    }
}
