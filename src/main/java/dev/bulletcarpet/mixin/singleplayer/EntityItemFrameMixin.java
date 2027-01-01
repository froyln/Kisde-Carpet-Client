package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFrameEntity.class)
public abstract class EntityItemFrameMixin {
    @Inject(method = "dropItemOrItemFrame(Lnet/minecraft/entity/Entity;Z)V", at = @At("HEAD"), cancellable = true)
    private void kisde$duplicationFixItemFrame(Entity entityIn, boolean dropSelf, CallbackInfo ci) {
        ItemFrameEntity self = (ItemFrameEntity) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.duplicationFixItemFrame
                && self.removed) {
            ci.cancel();
        }
    }
}
