package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.passive.animal.ChestedHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChestedHorseEntity.class)
public abstract class AbstractChestHorseMixin extends HorseBaseEntity {
    protected AbstractChestHorseMixin(World worldIn) {
        super(worldIn);
    }

    @Redirect(
            method = "interactMob(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/InteractionHand;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/mob/passive/animal/ChestedHorseEntity;putPlayerOnBack(Lnet/minecraft/entity/living/player/PlayerEntity;)V")
    )
    private void kisde$breedingMountingDisabled(ChestedHorseEntity self, PlayerEntity player, PlayerEntity interactPlayer, InteractionHand hand) {
        if (SingleplayerCarpetSettings.isActiveForWorld(self.world)
                && SingleplayerCarpetSettings.breedingMountingDisabled) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.isEmpty()) {
                Item item = held.getItem();
                if (self instanceof LlamaEntity
                        && (item == Items.WHEAT || item == Item.byBlock(Blocks.HAY))) {
                    return;
                }
                if (self instanceof DonkeyEntity
                        && (item == Items.GOLDEN_CARROT || item == Items.GOLDEN_APPLE)) {
                    return;
                }
            }
        }
        this.putPlayerOnBack(player);
    }
}
