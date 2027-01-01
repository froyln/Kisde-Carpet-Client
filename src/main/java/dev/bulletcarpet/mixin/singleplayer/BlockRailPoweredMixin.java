package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.PoweredRailBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(PoweredRailBlock.class)
public abstract class BlockRailPoweredMixin {
    @ModifyConstant(method = "isPoweredByConnectedRails", constant = @Constant(intValue = 8))
    private int kisde$customRailPowerLimit(int original, World worldIn, BlockPos pos, BlockState state,
                                           boolean p_176566_4_, int p_176566_5_) {
        if (SingleplayerCarpetSettings.isActiveForWorld(worldIn)) {
            return Math.max(0, SingleplayerCarpetSettings.railPowerLimit - 1);
        }
        return original;
    }
}
