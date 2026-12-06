package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerChunkMap.class)
public abstract class PlayerChunkMapMixin {
    @Inject(method = "updateMovingPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$spectatorsDontLoadChunks(EntityPlayerMP player, CallbackInfo ci) {
        if (player != null
                && player.isSpectator()
                && SingleplayerCarpetSettings.isActiveForServerWorld(player.world)
                && SingleplayerCarpetSettings.spectatorsDontLoadChunks) {
            ci.cancel();
        }
    }
}
