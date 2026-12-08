package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemBlock.class)
public abstract class ItemBlockPlacementMixin {
    @Shadow
    @Final
    protected Block block;

    @Inject(
            method = "onItemUse(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Lnet/minecraft/util/EnumActionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$disableBedrockPlacement(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand,
                                               EnumFacing facing, float hitX, float hitY, float hitZ,
                                               CallbackInfoReturnable<EnumActionResult> cir) {
        if (this.block == Blocks.BEDROCK
                && SingleplayerCarpetSettings.isActiveForWorld(worldIn)
                && SingleplayerCarpetSettings.disableBedrockPlacement) {
            cir.setReturnValue(EnumActionResult.FAIL);
        }
    }

    @Redirect(
            method = "onItemUse(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Lnet/minecraft/util/EnumActionResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;mayPlace(Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;ZLnet/minecraft/util/EnumFacing;Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$ignoreEntityOnPlace(World world, Block blockIn, BlockPos pos, boolean skipCollisionCheck,
                                              EnumFacing sidePlacedOn, Entity placer,
                                              EntityPlayer player, World worldIn, BlockPos posIn, EnumHand hand,
                                              EnumFacing facing, float hitX, float hitY, float hitZ) {
        boolean ignore = skipCollisionCheck
                || (SingleplayerCarpetSettings.isActiveForWorld(world)
                && (SingleplayerCarpetSettings.ignoreEntityWhenPlacing
                || (SingleplayerCarpetSettings.blockPlacementIgnoreEntity && player.isCreative())));
        return world.mayPlace(blockIn, pos, ignore, sidePlacedOn, placer);
    }

    @Redirect(
            method = "canPlaceBlockOnSide(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;mayPlace(Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;ZLnet/minecraft/util/EnumFacing;Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$ignoreEntityCanPlace(World world, Block blockIn, BlockPos pos, boolean skipCollisionCheck,
                                               EnumFacing sidePlacedOn, Entity placer,
                                               World worldIn, BlockPos posIn, EnumFacing sideIn,
                                               EntityPlayer player, net.minecraft.item.ItemStack stack) {
        boolean ignore = skipCollisionCheck
                || (SingleplayerCarpetSettings.isActiveForWorld(world)
                && (SingleplayerCarpetSettings.ignoreEntityWhenPlacing
                || (SingleplayerCarpetSettings.blockPlacementIgnoreEntity && player != null && player.isCreative())));
        return world.mayPlace(blockIn, pos, ignore, sidePlacedOn, placer);
    }
}
