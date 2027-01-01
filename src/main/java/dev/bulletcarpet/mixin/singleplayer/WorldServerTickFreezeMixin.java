package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.world.PortalForcer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerWorld.class)
public abstract class WorldServerTickFreezeMixin {
    @Inject(method = "tickWeather()V", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeWeather(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/NaturalSpawner;tick(Lnet/minecraft/server/world/ServerWorld;ZZZ)I")
    )
    private int kisde$freezeMobSpawning(NaturalSpawner spawner, ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldServerIn)
                && !TickSpeedHelper.processEntities) {
            return 0;
        }
        return spawner.tick(worldServerIn, spawnHostileMobs, spawnPeacefulMobs, spawnOnSetTickRate);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldData;setTime(J)V")
    )
    private void kisde$freezeWorldTotalTime(WorldData worldInfo, long time) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        worldInfo.setTime(time);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldData;setTimeOfDay(J)V", ordinal = 1)
    )
    private void kisde$freezeWorldTime(WorldData worldInfo, long time) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        worldInfo.setTimeOfDay(time);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/PortalForcer;tick(J)V")
    )
    private void kisde$freezePortalForcer(PortalForcer teleporter, long worldTime) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        teleporter.tick(worldTime);
    }

    @Inject(method = "doScheduledTicks(Z)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeScheduledBlockTicks(boolean runAllPending, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @ModifyConstant(method = "doScheduledTicks(Z)Z", constant = @Constant(intValue = 65536))
    private int kisde$customTileTickLimit(int original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)) {
            return SingleplayerCarpetSettings.tileTickLimit;
        }
        return original;
    }

    @Inject(method = "tickChunks()V", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeRandomBlockTicks(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            ci.cancel();
        }
    }

    @Inject(method = "doBlockEvents()V", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeQueuedBlockEvents(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities
                && SingleplayerCarpetSettings.freezeBlockEventsOnTickFreeze) {
            ci.cancel();
        }
    }
}
