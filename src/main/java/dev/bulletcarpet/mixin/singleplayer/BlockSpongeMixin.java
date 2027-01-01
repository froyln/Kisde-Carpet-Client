package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SpongeBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

@Mixin(SpongeBlock.class)
public abstract class BlockSpongeMixin extends Block {
    protected BlockSpongeMixin(Material materialIn) {
        super(materialIn);
    }

    @Override
    public void randomTick(World worldIn, BlockPos pos, BlockState state, Random random) {
        super.randomTick(worldIn, pos, state, random);
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.spongeRandom) {
            return;
        }
        boolean touchesWater = false;
        boolean touchesWet = false;
        for (Direction facing : Direction.values()) {
            BlockPos neighbor = pos.offset(facing);
            BlockState neighborState = worldIn.getBlockState(neighbor);
            if (neighborState.getMaterial() == Material.WATER) {
                touchesWater = true;
            }
            if (neighborState.getBlock() == Blocks.SPONGE && neighborState.get(SpongeBlock.WET)) {
                touchesWet = true;
            }
        }
        boolean isWet = state.get(SpongeBlock.WET);
        if (isWet && !touchesWater && worldIn.hasSkyAccess(pos.up()) && worldIn.isSunny() && !worldIn.isRaining(pos.up())) {
            worldIn.setBlockState(pos, state.set(SpongeBlock.WET, Boolean.FALSE), 2);
        } else if (!isWet && (touchesWet || touchesWater || worldIn.isRaining(pos.up())) && random.nextInt(3) == 0) {
            worldIn.setBlockState(pos, state.set(SpongeBlock.WET, Boolean.TRUE), 2);
        }
    }
}
