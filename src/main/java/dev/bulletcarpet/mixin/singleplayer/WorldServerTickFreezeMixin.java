package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldServer.class)
public abstract class WorldServerTickFreezeMixin {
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
