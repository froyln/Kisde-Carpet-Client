package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.commands.CommandTickingArea;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkCache.class)
public abstract class ChunkProviderServerMixin {
    @Shadow
    @Final
    private ServerWorld world;

    @Inject(method = "unloadChunk(Lnet/minecraft/world/chunk/WorldChunk;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$simulatePermaloaderUnload(WorldChunk chunkIn, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && (SingleplayerCarpetSettings.simulatePermaloader
                || (chunkIn != null && CommandTickingArea.isTickingArea(
                this.world.dimension.getType().getId(), chunkIn.chunkX, chunkIn.chunkZ)))) {
            ci.cancel();
        }
    }

    @Inject(method = "unloadAllChunks()V", at = @At("HEAD"), cancellable = true)
    private void kisde$simulatePermaloaderUnloadAll(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.simulatePermaloader) {
            ci.cancel();
        }
    }
}
