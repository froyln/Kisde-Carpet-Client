package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldServer.class)
public abstract class WorldServerTickFreezeMixin {
    @Inject(method = "updateWeather()V", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeWeather(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldEntitySpawner;findChunksForSpawning(Lnet/minecraft/world/WorldServer;ZZZ)I")
    )
    private int kisde$freezeMobSpawning(WorldEntitySpawner spawner, WorldServer worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldServerIn)
                && !TickSpeedHelper.processEntities) {
            return 0;
        }
        return spawner.findChunksForSpawning(worldServerIn, spawnHostileMobs, spawnPeacefulMobs, spawnOnSetTickRate);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/storage/WorldInfo;setWorldTotalTime(J)V")
    )
    private void kisde$freezeWorldTotalTime(WorldInfo worldInfo, long time) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        worldInfo.setWorldTotalTime(time);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/storage/WorldInfo;setWorldTime(J)V", ordinal = 1)
    )
    private void kisde$freezeWorldTime(WorldInfo worldInfo, long time) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        worldInfo.setWorldTime(time);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Teleporter;removeStalePortalLocations(J)V")
    )
    private void kisde$freezePortalForcer(Teleporter teleporter, long worldTime) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        teleporter.removeStalePortalLocations(worldTime);
    }

    @Inject(method = "tickUpdates(Z)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeScheduledBlockTicks(boolean runAllPending, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @ModifyConstant(method = "tickUpdates(Z)Z", constant = @Constant(intValue = 65536))
    private int kisde$customTileTickLimit(int original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)) {
            return SingleplayerCarpetSettings.tileTickLimit;
        }
        return original;
    }

    @Inject(method = "updateBlocks()V", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeRandomBlockTicks(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            ci.cancel();
        }
    }

    @Inject(method = "sendQueuedBlockEvents()V", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeQueuedBlockEvents(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities
                && SingleplayerCarpetSettings.freezeBlockEventsOnTickFreeze) {
            ci.cancel();
        }
    }
}
