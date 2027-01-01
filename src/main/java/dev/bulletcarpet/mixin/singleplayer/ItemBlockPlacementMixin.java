package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class ItemBlockPlacementMixin {
    @Shadow
    @Final
    protected Block block;

    @Inject(
            method = "useOn(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/Direction;FFF)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$disableBedrockPlacement(PlayerEntity player, World worldIn, BlockPos pos, InteractionHand hand,
                                               Direction facing, float hitX, float hitY, float hitZ,
                                               CallbackInfoReturnable<InteractionResult> cir) {
        if (this.block == Blocks.BEDROCK
                && SingleplayerCarpetSettings.isActiveForWorld(worldIn)
                && SingleplayerCarpetSettings.disableBedrockPlacement) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Redirect(
            method = "useOn(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/Direction;FFF)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;canPlace(Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;ZLnet/minecraft/util/math/Direction;Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$ignoreEntityOnPlace(World world, Block blockIn, BlockPos pos, boolean skipCollisionCheck,
                                              Direction sidePlacedOn, Entity placer,
                                              PlayerEntity player, World worldIn, BlockPos posIn, InteractionHand hand,
                                              Direction facing, float hitX, float hitY, float hitZ) {
        boolean ignore = skipCollisionCheck
                || (SingleplayerCarpetSettings.isActiveForWorld(world)
                && (SingleplayerCarpetSettings.ignoreEntityWhenPlacing
                || (SingleplayerCarpetSettings.blockPlacementIgnoreEntity && player.isCreative())));
        return world.canPlace(blockIn, pos, ignore, sidePlacedOn, placer);
    }

    @Redirect(
            method = "onPlace(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/item/ItemStack;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;canPlace(Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;ZLnet/minecraft/util/math/Direction;Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$ignoreEntityCanPlace(World world, Block blockIn, BlockPos pos, boolean skipCollisionCheck,
                                               Direction sidePlacedOn, Entity placer,
                                               World worldIn, BlockPos posIn, Direction sideIn,
                                               PlayerEntity player, net.minecraft.item.ItemStack stack) {
        boolean ignore = skipCollisionCheck
                || (SingleplayerCarpetSettings.isActiveForWorld(world)
                && (SingleplayerCarpetSettings.ignoreEntityWhenPlacing
                || (SingleplayerCarpetSettings.blockPlacementIgnoreEntity && player != null && player.isCreative())));
        return world.canPlace(blockIn, pos, ignore, sidePlacedOn, placer);
    }
}
