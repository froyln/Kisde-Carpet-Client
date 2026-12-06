package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemShulkerBox;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public abstract class EntityItemMixin {
    @Redirect(
            method = "combineItems(Lnet/minecraft/entity/item/EntityItem;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getMaxStackSize()I")
    )
    private int kisde$stackableEmptyShulkersGround(ItemStack stack) {
        EntityItem self = (EntityItem) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.stackableEmptyShulkerBoxes
                && !stack.hasTagCompound()
                && stack.getItem() instanceof ItemShulkerBox) {
            return 64;
        }
        return stack.getMaxStackSize();
    }

    @Inject(method = "onCollideWithPlayer(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("HEAD"))
    private void kisde$beginPickupStacking(EntityPlayer entityIn, CallbackInfo ci) {
        if (entityIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(entityIn.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
    }

    @Inject(method = "onCollideWithPlayer(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("RETURN"))
    private void kisde$endPickupStacking(EntityPlayer entityIn, CallbackInfo ci) {
        if (entityIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(entityIn.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }
}
