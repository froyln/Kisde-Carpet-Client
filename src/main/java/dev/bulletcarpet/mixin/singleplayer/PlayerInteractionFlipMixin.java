package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.BlockRotatorHelper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInteractionManager.class)
public abstract class PlayerInteractionFlipMixin {
    @Inject(
            method = "processRightClickBlock(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;FFF)Lnet/minecraft/util/EnumActionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$flippinCactus(EntityPlayer player, World worldIn, ItemStack stack, EnumHand hand,
                                     BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ,
                                     CallbackInfoReturnable<EnumActionResult> cir) {
        if (hand != EnumHand.MAIN_HAND) {
            return;
        }
        IBlockState state = worldIn.getBlockState(pos);
        if (BlockRotatorHelper.flipBlockWithCactus(worldIn, pos, state, player, facing, hitX, hitY, hitZ)) {
            cir.setReturnValue(EnumActionResult.SUCCESS);
        }
    }
}
