package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.commands.CommandTickingArea;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkProviderServer.class)
public abstract class ChunkProviderServerMixin {
    @Shadow
    @Final
    private WorldServer world;

    @Inject(method = "queueUnload(Lnet/minecraft/world/chunk/Chunk;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$simulatePermaloaderUnload(Chunk chunkIn, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && (SingleplayerCarpetSettings.simulatePermaloader
                || (chunkIn != null && CommandTickingArea.isTickingArea(
                this.world.provider.getDimensionType().getId(), chunkIn.x, chunkIn.z)))) {
            ci.cancel();
        }
    }

    @Inject(method = "queueUnloadAll()V", at = @At("HEAD"), cancellable = true)
    private void kisde$simulatePermaloaderUnloadAll(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.simulatePermaloader) {
            ci.cancel();
        }
    }
}
