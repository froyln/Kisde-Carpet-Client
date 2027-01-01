package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldLightMixin {
    @Inject(method = "updateLight(Lnet/minecraft/world/LightType;Lnet/minecraft/util/math/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$disableLightUpdates(LightType lightType, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.disableLightUpdates) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
