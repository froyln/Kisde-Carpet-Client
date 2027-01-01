package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class EntityPlayerSpectateMixin {
    @Inject(method = "setCamera(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$disableSpectatePlayers(Entity entityToSpectate, CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        if (entityToSpectate != null
                && entityToSpectate != self
                && entityToSpectate instanceof PlayerEntity
                && SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.cameraModeDisableSpectatePlayers) {
            ci.cancel();
        }
    }
}
