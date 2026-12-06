package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockPumpkin.class)
public abstract class BlockPumpkinMixin {
    @Redirect(
            method = "canPlaceBlockAt(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/IBlockState;isTopSolid()Z")
    )
    private boolean kisde$relaxedPumpkinPlacement(IBlockState state, World worldIn, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForWorld(worldIn)
                && SingleplayerCarpetSettings.relaxedBlockPlacement) {
            return true;
        }
        return state.isTopSolid();
    }
}
