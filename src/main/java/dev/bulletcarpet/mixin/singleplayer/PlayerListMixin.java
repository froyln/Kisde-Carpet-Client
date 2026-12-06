package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.fakeplayer.NetHandlerPlayServerFake;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;
import net.minecraft.world.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
}
