package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public abstract class EntityItemMixin {
    @Inject(method = "onCollideWithPlayer(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("HEAD"))
    private void kisde$beginPickupStacking(EntityPlayer entityIn, CallbackInfo ci) {
        if (entityIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(entityIn.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.PLAYER_INVENTORY_STACKING.set(Boolean.TRUE);
        }
    }

    @Inject(method = "onCollideWithPlayer(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("RETURN"))
    private void kisde$endPickupStacking(EntityPlayer entityIn, CallbackInfo ci) {
        SingleplayerMixinState.PLAYER_INVENTORY_STACKING.set(Boolean.FALSE);
    }
}
