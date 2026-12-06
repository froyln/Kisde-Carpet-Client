package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockRailPowered;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BlockRailPowered.class)
public abstract class BlockRailPoweredMixin {
    @ModifyConstant(method = "findPoweredRailSignal", constant = @Constant(intValue = 8))
    private int kisde$customRailPowerLimit(int original, World worldIn, BlockPos pos, IBlockState state,
                                           boolean p_176566_4_, int p_176566_5_) {
        if (SingleplayerCarpetSettings.isActiveForWorld(worldIn)) {
            return Math.max(0, SingleplayerCarpetSettings.railPowerLimit - 1);
        }
        return original;
    }
}
