package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockEnderChest.class)
public abstract class BlockEnderChestMixin {
    @Redirect(
            method = "onBlockActivated(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/IBlockState;isNormalCube()Z")
    )
    private boolean kisde$openEnderChestForcibly(IBlockState aboveState, World worldIn, BlockPos pos, IBlockState state,
                                                 EntityPlayer playerIn, EnumHand hand, EnumFacing facing,
                                                 float hitX, float hitY, float hitZ) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.creativeOpenContainerForcibly
                && playerIn.isCreative()) {
            return false;
        }
        return aboveState.isNormalCube();
    }
}
