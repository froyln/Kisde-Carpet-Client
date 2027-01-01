package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SlabItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SlabItem.class)
public abstract class ItemSlabPlacementMixin {
    @Redirect(
            method = "useOn(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/Direction;FFF)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isUnobstructed(Lnet/minecraft/util/math/Box;)Z")
    )
    private boolean kisde$ignoreEntityOnSlabUse(World world, Box aabb,
                                                PlayerEntity player, World worldIn, BlockPos pos, InteractionHand hand,
                                                Direction facing, float hitX, float hitY, float hitZ) {
        if (SingleplayerCarpetSettings.isActiveForWorld(world)
                && (SingleplayerCarpetSettings.ignoreEntityWhenPlacing
                || (SingleplayerCarpetSettings.blockPlacementIgnoreEntity && player.isCreative()))) {
            return true;
        }
        return world.isUnobstructed(aabb);
    }

    @Redirect(
            method = "combineSlabs(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Ljava/lang/Object;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isUnobstructed(Lnet/minecraft/util/math/Box;)Z")
    )
    private boolean kisde$ignoreEntityOnSlabTryPlace(World world, Box aabb,
                                                     PlayerEntity player, ItemStack stack, World worldIn,
                                                     BlockPos pos, Object itemInStack) {
        if (SingleplayerCarpetSettings.isActiveForWorld(world)
                && (SingleplayerCarpetSettings.ignoreEntityWhenPlacing
                || (SingleplayerCarpetSettings.blockPlacementIgnoreEntity && player.isCreative()))) {
            return true;
        }
        return world.isUnobstructed(aabb);
    }
}
