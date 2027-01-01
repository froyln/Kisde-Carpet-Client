package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShulkerBoxItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class EntityItemMixin {
    @Redirect(
            method = "mergeWith(Lnet/minecraft/entity/ItemEntity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getMaxSize()I")
    )
    private int kisde$stackableEmptyShulkersGround(ItemStack stack) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.stackableEmptyShulkerBoxes
                && !stack.hasNbt()
                && stack.getItem() instanceof ShulkerBoxItem) {
            return 64;
        }
        return stack.getMaxSize();
    }

    @Inject(method = "onPlayerCollision(Lnet/minecraft/entity/living/player/PlayerEntity;)V", at = @At("HEAD"))
    private void kisde$beginPickupStacking(PlayerEntity entityIn, CallbackInfo ci) {
        if (entityIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(entityIn.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
    }

    @Inject(method = "onPlayerCollision(Lnet/minecraft/entity/living/player/PlayerEntity;)V", at = @At("RETURN"))
    private void kisde$endPickupStacking(PlayerEntity entityIn, CallbackInfo ci) {
        if (entityIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(entityIn.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }
}
