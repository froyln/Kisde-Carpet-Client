package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.Tickable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public abstract class WorldEntityTickFreezeMixin {
    @Inject(method = "tickEntity(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$freezeEntityUpdate(Entity entity, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities
                && !(entity instanceof PlayerEntity)) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "tickEntities()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Tickable;tick()V")
    )
    private void kisde$freezeTileEntityUpdate(Tickable tickable) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        tickable.tick();
    }
}
