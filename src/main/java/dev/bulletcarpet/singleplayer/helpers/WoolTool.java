package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.block.Blocks;
import net.minecraft.block.ColoredBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public final class WoolTool {
    private WoolTool() {
    }

    @Nullable
    public static DyeColor getWoolColorAtPosition(World world, BlockPos pos) {
        if (world == null || pos == null) {
            return null;
        }
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() != Blocks.WOOL) {
            return null;
        }
        return state.get(ColoredBlock.COLOR);
    }
}
