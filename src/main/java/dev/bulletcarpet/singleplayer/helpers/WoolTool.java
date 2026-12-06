package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.block.BlockColored;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public final class WoolTool {
    private WoolTool() {
    }

    @Nullable
    public static EnumDyeColor getWoolColorAtPosition(World world, BlockPos pos) {
        if (world == null || pos == null) {
            return null;
        }
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() != Blocks.WOOL) {
            return null;
        }
        return state.getValue(BlockColored.COLOR);
    }
}
