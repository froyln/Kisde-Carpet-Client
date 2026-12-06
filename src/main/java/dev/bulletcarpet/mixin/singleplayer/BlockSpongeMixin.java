package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSponge;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

@Mixin(BlockSponge.class)
public abstract class BlockSpongeMixin extends Block {
    protected BlockSpongeMixin(Material materialIn) {
        super(materialIn);
    }

    @Override
    public void randomTick(World worldIn, BlockPos pos, IBlockState state, Random random) {
        super.randomTick(worldIn, pos, state, random);
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.spongeRandom) {
            return;
        }
        boolean touchesWater = false;
        boolean touchesWet = false;
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos neighbor = pos.offset(facing);
            IBlockState neighborState = worldIn.getBlockState(neighbor);
            if (neighborState.getMaterial() == Material.WATER) {
                touchesWater = true;
            }
            if (neighborState.getBlock() == Blocks.SPONGE && neighborState.getValue(BlockSponge.WET)) {
                touchesWet = true;
            }
        }
        boolean isWet = state.getValue(BlockSponge.WET);
        if (isWet && !touchesWater && worldIn.canSeeSky(pos.up()) && worldIn.isDaytime() && !worldIn.isRainingAt(pos.up())) {
            worldIn.setBlockState(pos, state.withProperty(BlockSponge.WET, Boolean.FALSE), 2);
        } else if (!isWet && (touchesWet || touchesWater || worldIn.isRainingAt(pos.up())) && random.nextInt(3) == 0) {
            worldIn.setBlockState(pos, state.withProperty(BlockSponge.WET, Boolean.TRUE), 2);
        }
    }
}
