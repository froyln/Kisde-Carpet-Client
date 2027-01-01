package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndGatewayBlockEntity.class)
public abstract class TileEntityEndGatewayMixin extends EndPortalBlockEntity {
    @Inject(method = "isOnCooldown()Z", at = @At("HEAD"), cancellable = true)
    private void kisde$bypassEndGatewayCooldown(CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && !SingleplayerCarpetSettings.endGatewayCooldown) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
