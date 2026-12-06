package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryPlayer.class)
public abstract class InventoryPlayerMixin {
    @Shadow
    public EntityPlayer player;

    @Inject(method = "addItemStackToInventory(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"))
    private void kisde$beginAddStacking(ItemStack itemStackIn, CallbackInfoReturnable<Boolean> cir) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
    }

    @Inject(method = "addItemStackToInventory(Lnet/minecraft/item/ItemStack;)Z", at = @At("RETURN"))
    private void kisde$endAddStacking(ItemStack itemStackIn, CallbackInfoReturnable<Boolean> cir) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }
}
