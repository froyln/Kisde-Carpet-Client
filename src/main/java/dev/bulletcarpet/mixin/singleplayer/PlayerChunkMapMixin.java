package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerChunkMap;
import net.minecraft.util.math.MathHelper;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerChunkMap.class)
public abstract class PlayerChunkMapMixin {
    @Unique
    private static double kisde$floorIfEnabled(EntityPlayerMP player, double value) {
        if (player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(player.world)
                && SingleplayerCarpetSettings.playerChunkLoadingFix) {
            return MathHelper.floor(value);
        }
        return value;
    }

    @Inject(method = "updateMovingPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$spectatorsDontLoadChunks(EntityPlayerMP player, CallbackInfo ci) {
        if (player != null
                && player.isSpectator()
                && SingleplayerCarpetSettings.isActiveForServerWorld(player.world)
                && SingleplayerCarpetSettings.spectatorsDontLoadChunks) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "addPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;posX:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$addPlayerPosX(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.posX);
    }

    @Redirect(
            method = "addPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;posZ:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$addPlayerPosZ(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.posZ);
    }

    @Redirect(
            method = "removePlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;managedPosX:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$removePlayerManagedX(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.managedPosX);
    }

    @Redirect(
            method = "removePlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;managedPosZ:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$removePlayerManagedZ(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.managedPosZ);
    }

    @Redirect(
            method = "updateMovingPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;posX:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$updatePlayerPosX(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.posX);
    }

    @Redirect(
            method = "updateMovingPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;posZ:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$updatePlayerPosZ(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.posZ);
    }

    @Redirect(
            method = "updateMovingPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;managedPosX:D", opcode = Opcodes.GETFIELD, ordinal = 1)
    )
    private double kisde$updatePlayerManagedX(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.managedPosX);
    }

    @Redirect(
            method = "updateMovingPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;managedPosZ:D", opcode = Opcodes.GETFIELD, ordinal = 1)
    )
    private double kisde$updatePlayerManagedZ(EntityPlayerMP player) {
        return kisde$floorIfEnabled(player, player.managedPosZ);
    }
}
