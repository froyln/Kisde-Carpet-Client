package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.tileentity.TileEntityEndGateway;
import net.minecraft.tileentity.TileEntityEndPortal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TileEntityEndGateway.class)
public abstract class TileEntityEndGatewayMixin extends TileEntityEndPortal {
    @Inject(method = "isCoolingDown()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$bypassEndGatewayCooldown(CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && !SingleplayerCarpetSettings.endGatewayCooldown) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
