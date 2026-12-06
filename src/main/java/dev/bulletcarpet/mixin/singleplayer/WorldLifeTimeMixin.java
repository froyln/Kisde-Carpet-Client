package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.LifeTimeTrackerHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public abstract class WorldLifeTimeMixin {
    @Inject(method = "onEntityAdded(Lnet/minecraft/entity/Entity;)V", at = @At("TAIL"))
    private void kisde$trackEntitySpawn(Entity entityIn, CallbackInfo ci) {
        World self = (World) (Object) this;
        if (LifeTimeTrackerHelper.isTracking() && SingleplayerCarpetSettings.isActiveForServerWorld(self)) {
            MinecraftServer server = self.getMinecraftServer();
            if (server != null) {
                LifeTimeTrackerHelper.onSpawn(entityIn, server.getTickCounter());
            }
        }
    }

    @Inject(method = "onEntityRemoved(Lnet/minecraft/entity/Entity;)V", at = @At("TAIL"))
    private void kisde$trackEntityRemoval(Entity entityIn, CallbackInfo ci) {
        World self = (World) (Object) this;
        if (LifeTimeTrackerHelper.isTracking() && SingleplayerCarpetSettings.isActiveForServerWorld(self)) {
            MinecraftServer server = self.getMinecraftServer();
            if (server != null) {
                LifeTimeTrackerHelper.onRemoved(entityIn, server.getTickCounter());
            }
        }
    }
}
