package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItemFrame.class)
public abstract class EntityItemFrameMixin {
    @Inject(method = "dropItemOrSelf(Lnet/minecraft/entity/Entity;Z)V", at = @At("HEAD"), cancellable = true)
    private void kisde$duplicationFixItemFrame(Entity entityIn, boolean dropSelf, CallbackInfo ci) {
        EntityItemFrame self = (EntityItemFrame) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.duplicationFixItemFrame
                && self.isDead) {
            ci.cancel();
        }
    }
}
