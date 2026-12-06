package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneRepeater;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

@Mixin(BlockRedstoneDiode.class)
public abstract class BlockRedstoneDiodeMixin {
    @Shadow
    protected abstract int getTickDelay(IBlockState state);

    @Shadow
    protected abstract int getDelay(IBlockState state);

    @Unique
    private int kisde$terracottaRepeaterDelay(IBlockState state, World world, BlockPos pos, int fallback) {
        if ((Object) this instanceof BlockRedstoneRepeater
                && SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.repeaterPoweredTerracotta) {
            IBlockState below = world.getBlockState(pos.down());
            Block block = below.getBlock();
            if (block == Blocks.STAINED_HARDENED_CLAY) {
                int delay = block.getMetaFromState(below);
                if (delay == 0) {
                    delay = 100;
                }
                return state.getValue(BlockRedstoneRepeater.DELAY) * delay;
            }
        }
        return fallback;
    }

    @Redirect(
            method = "updateTick(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Ljava/util/Random;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockRedstoneDiode;getTickDelay(Lnet/minecraft/block/state/IBlockState;)I")
    )
    private int kisde$updateTickDelay(BlockRedstoneDiode self, IBlockState state, World worldIn, BlockPos pos, IBlockState origState, Random rand) {
        return kisde$terracottaRepeaterDelay(state, worldIn, pos, this.getTickDelay(state));
    }

    @Redirect(
            method = "updateState(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockRedstoneDiode;getDelay(Lnet/minecraft/block/state/IBlockState;)I")
    )
    private int kisde$updateStateDelay(BlockRedstoneDiode self, IBlockState state, World worldIn, BlockPos pos, IBlockState origState) {
        return kisde$terracottaRepeaterDelay(state, worldIn, pos, this.getDelay(state));
    }
}
