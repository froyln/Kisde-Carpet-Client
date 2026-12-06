package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.fakeplayer.NetHandlerPlayServerFake;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Redirect(
            method = "initializeConnectionToPlayer(Lnet/minecraft/network/NetworkManager;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/management/PlayerList;readPlayerDataFromFile(Lnet/minecraft/entity/player/EntityPlayerMP;)Lnet/minecraft/nbt/NBTTagCompound;")
    )
    private NBTTagCompound kisde$resetFakePlayerPos(PlayerList list, EntityPlayerMP playerIn) {
        NBTTagCompound nbt = list.readPlayerDataFromFile(playerIn);
        if (playerIn instanceof EntityPlayerMPFake) {
            ((EntityPlayerMPFake) playerIn).resetToSetPosition();
        }
        return nbt;
    }

    @Redirect(
            method = "initializeConnectionToPlayer(Lnet/minecraft/network/NetworkManager;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At(value = "NEW", target = "net/minecraft/network/NetHandlerPlayServer")
    )
    private NetHandlerPlayServer kisde$createFakeNetHandler(MinecraftServer server, NetworkManager netManager, EntityPlayerMP playerIn) {
        if (playerIn instanceof EntityPlayerMPFake) {
            return new NetHandlerPlayServerFake(server, netManager, playerIn);
        }
        return new NetHandlerPlayServer(server, netManager, playerIn);
    }

    @Inject(
            method = "initializeConnectionToPlayer(Lnet/minecraft/network/NetworkManager;Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            at = @At("TAIL")
    )
    private void kisde$alwaysSetSurvival(NetworkManager netManager, EntityPlayerMP playerIn, CallbackInfo ci) {
        if (playerIn != null
                && !(playerIn instanceof EntityPlayerMPFake)
                && SingleplayerCarpetSettings.isActiveForServerWorld(playerIn.world)
                && SingleplayerCarpetSettings.alwaysSetPlayerIntoSurvival) {
            playerIn.setGameType(GameType.SURVIVAL);
        }
    }

    @Inject(
            method = "recreatePlayerEntity(Lnet/minecraft/entity/player/EntityPlayerMP;IZ)Lnet/minecraft/entity/player/EntityPlayerMP;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/management/PlayerChunkMap;removePlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V", shift = At.Shift.AFTER)
    )
    private void kisde$playersTurningInvisibleRespawn(EntityPlayerMP playerIn, int dimension, boolean conqueredEnd, CallbackInfoReturnable<EntityPlayerMP> cir) {
        if (playerIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(playerIn.world)
                && SingleplayerCarpetSettings.playersTurningInvisibleFix) {
            playerIn.getServerWorld().getChunk(playerIn.chunkCoordX, playerIn.chunkCoordZ)
                    .removeEntityAtIndex(playerIn, playerIn.chunkCoordY);
        }
    }

    @Redirect(
            method = "changePlayerDimension(Lnet/minecraft/entity/player/EntityPlayerMP;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;removeEntityDangerously(Lnet/minecraft/entity/Entity;)V")
    )
    private void kisde$playersTurningInvisibleDim(WorldServer world, Entity entity) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.playersTurningInvisibleFix) {
            world.removeEntity(entity);
            return;
        }
        world.removeEntityDangerously(entity);
    }

    @Inject(
            method = "transferEntityToWorld(Lnet/minecraft/entity/Entity;ILnet/minecraft/world/WorldServer;Lnet/minecraft/world/WorldServer;)V",
            at = @At("TAIL")
    )
    private void kisde$playersTurningInvisibleTransfer(Entity entityIn, int lastDimension, WorldServer oldWorldIn, WorldServer toWorldIn, CallbackInfo ci) {
        if (entityIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(oldWorldIn)
                && SingleplayerCarpetSettings.playersTurningInvisibleFix
                && entityIn.addedToChunk
                && oldWorldIn.getChunkProvider().chunkExists(entityIn.chunkCoordX, entityIn.chunkCoordZ)) {
            oldWorldIn.getChunk(entityIn.chunkCoordX, entityIn.chunkCoordZ)
                    .removeEntityAtIndex(entityIn, entityIn.chunkCoordY);
        }
    }
}
