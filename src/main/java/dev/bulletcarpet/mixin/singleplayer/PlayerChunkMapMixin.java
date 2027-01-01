package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public abstract class PlayerChunkMapMixin {
    @Unique
    private static double kisde$floorIfEnabled(ServerPlayerEntity player, double value) {
        if (player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(player.world)
                && SingleplayerCarpetSettings.playerChunkLoadingFix) {
            return MathHelper.floor(value);
        }
        return value;
    }

    @Inject(method = "movePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$spectatorsDontLoadChunks(ServerPlayerEntity player, CallbackInfo ci) {
        if (player != null
                && player.isSpectator()
                && SingleplayerCarpetSettings.isActiveForServerWorld(player.world)
                && SingleplayerCarpetSettings.spectatorsDontLoadChunks) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "addPlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;x:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$addPlayerPosX(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.x);
    }

    @Redirect(
            method = "addPlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;z:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$addPlayerPosZ(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.z);
    }

    @Redirect(
            method = "removePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;trackedX:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$removePlayerManagedX(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.trackedX);
    }

    @Redirect(
            method = "removePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;trackedZ:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$removePlayerManagedZ(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.trackedZ);
    }

    @Redirect(
            method = "movePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;x:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$updatePlayerPosX(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.x);
    }

    @Redirect(
            method = "movePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;z:D", opcode = Opcodes.GETFIELD, ordinal = 0)
    )
    private double kisde$updatePlayerPosZ(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.z);
    }

    @Redirect(
            method = "movePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;trackedX:D", opcode = Opcodes.GETFIELD, ordinal = 1)
    )
    private double kisde$updatePlayerManagedX(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.trackedX);
    }

    @Redirect(
            method = "movePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;trackedZ:D", opcode = Opcodes.GETFIELD, ordinal = 1)
    )
    private double kisde$updatePlayerManagedZ(ServerPlayerEntity player) {
        return kisde$floorIfEnabled(player, player.trackedZ);
    }
}
