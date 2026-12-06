package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.passive.AbstractChestHorse;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityDonkey;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractChestHorse.class)
public abstract class AbstractChestHorseMixin extends AbstractHorse {
    protected AbstractChestHorseMixin(World worldIn) {
        super(worldIn);
    }

    @Redirect(
            method = "processInteract(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/AbstractChestHorse;mountTo(Lnet/minecraft/entity/player/EntityPlayer;)V")
    )
    private void kisde$breedingMountingDisabled(AbstractChestHorse self, EntityPlayer player, EntityPlayer interactPlayer, EnumHand hand) {
        if (SingleplayerCarpetSettings.isActiveForWorld(self.world)
                && SingleplayerCarpetSettings.breedingMountingDisabled) {
            ItemStack held = player.getHeldItem(hand);
            if (!held.isEmpty()) {
                Item item = held.getItem();
                if (self instanceof EntityLlama
                        && (item == Items.WHEAT || item == Item.getItemFromBlock(Blocks.HAY_BLOCK))) {
                    return;
                }
                if (self instanceof EntityDonkey
                        && (item == Items.GOLDEN_CARROT || item == Items.GOLDEN_APPLE)) {
                    return;
                }
            }
        }
        this.mountTo(player);
    }
}
