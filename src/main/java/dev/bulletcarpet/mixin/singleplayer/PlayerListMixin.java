package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.fakeplayer.NetHandlerPlayServerFake;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerManager.class)
public abstract class PlayerListMixin {
    @Redirect(
            method = "onLogin(Lnet/minecraft/network/Connection;Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/PlayerManager;load(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)Lnet/minecraft/nbt/NbtCompound;")
    )
    private NbtCompound kisde$resetFakePlayerPos(PlayerManager list, ServerPlayerEntity playerIn) {
        NbtCompound nbt = list.load(playerIn);
        if (playerIn instanceof EntityPlayerMPFake) {
            ((EntityPlayerMPFake) playerIn).resetToSetPosition();
        }
        return nbt;
    }

    @Redirect(
            method = "onLogin(Lnet/minecraft/network/Connection;Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At(value = "NEW", target = "net/minecraft/server/network/handler/ServerPlayNetworkHandler")
    )
    private ServerPlayNetworkHandler kisde$createFakeNetHandler(MinecraftServer server, Connection netManager, ServerPlayerEntity playerIn) {
        if (playerIn instanceof EntityPlayerMPFake) {
            return new NetHandlerPlayServerFake(server, netManager, playerIn);
        }
        return new ServerPlayNetworkHandler(server, netManager, playerIn);
    }

    @Inject(
            method = "onLogin(Lnet/minecraft/network/Connection;Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V",
            at = @At("TAIL")
    )
    private void kisde$alwaysSetSurvival(Connection netManager, ServerPlayerEntity playerIn, CallbackInfo ci) {
        if (playerIn != null
                && !(playerIn instanceof EntityPlayerMPFake)
                && SingleplayerCarpetSettings.isActiveForServerWorld(playerIn.world)
                && SingleplayerCarpetSettings.alwaysSetPlayerIntoSurvival) {
            playerIn.setGameMode(GameMode.SURVIVAL);
        }
    }

    @Inject(
            method = "respawn(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;IZ)Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/ChunkMap;removePlayer(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)V", shift = At.Shift.AFTER)
    )
    private void kisde$playersTurningInvisibleRespawn(ServerPlayerEntity playerIn, int dimension, boolean conqueredEnd, CallbackInfoReturnable<ServerPlayerEntity> cir) {
        if (playerIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(playerIn.world)
                && SingleplayerCarpetSettings.playersTurningInvisibleFix) {
            playerIn.getServerWorld().getChunkAt(playerIn.chunkX, playerIn.chunkZ)
                    .removeEntity(playerIn, playerIn.chunkY);
        }
    }

    @Redirect(
            method = "changeDimension(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerWorld;removeEntityNow(Lnet/minecraft/entity/Entity;)V")
    )
    private void kisde$playersTurningInvisibleDim(ServerWorld world, Entity entity) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.playersTurningInvisibleFix) {
            world.removeEntity(entity);
            return;
        }
        world.removeEntityNow(entity);
    }

    @Inject(
            method = "changeDimension(Lnet/minecraft/entity/Entity;ILnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/world/ServerWorld;)V",
            at = @At("TAIL")
    )
    private void kisde$playersTurningInvisibleTransfer(Entity entityIn, int lastDimension, ServerWorld oldWorldIn, ServerWorld toWorldIn, CallbackInfo ci) {
        if (entityIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(oldWorldIn)
                && SingleplayerCarpetSettings.playersTurningInvisibleFix
                && entityIn.inChunk
                && oldWorldIn.getChunkSource().isChunkLoaded(entityIn.chunkX, entityIn.chunkZ)) {
            oldWorldIn.getChunkAt(entityIn.chunkX, entityIn.chunkZ)
                    .removeEntity(entityIn, entityIn.chunkY);
        }
    }
}
