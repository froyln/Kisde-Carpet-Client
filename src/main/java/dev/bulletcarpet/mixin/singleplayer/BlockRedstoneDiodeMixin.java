package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DiodeBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

@Mixin(DiodeBlock.class)
public abstract class BlockRedstoneDiodeMixin {
    @Shadow
    protected abstract int getTickingDelay(BlockState state);

    @Shadow
    protected abstract int getDelay(BlockState state);

    @Unique
    private int kisde$terracottaRepeaterDelay(BlockState state, World world, BlockPos pos, int fallback) {
        if ((Object) this instanceof RepeaterBlock
                && SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.repeaterPoweredTerracotta) {
            BlockState below = world.getBlockState(pos.down());
            Block block = below.getBlock();
            if (block == Blocks.STAINED_HARDENED_CLAY) {
                int delay = block.getMetadataFromState(below);
                if (delay == 0) {
                    delay = 100;
                }
                return state.get(RepeaterBlock.DELAY) * delay;
            }
        }
        return fallback;
    }

    @Redirect(
            method = "tick(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Ljava/util/Random;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/DiodeBlock;getTickingDelay(Lnet/minecraft/block/state/BlockState;)I")
    )
    private int kisde$updateTickDelay(DiodeBlock self, BlockState state, World worldIn, BlockPos pos, BlockState origState, Random rand) {
        return kisde$terracottaRepeaterDelay(state, worldIn, pos, this.getTickingDelay(state));
    }

    @Redirect(
            method = "checkOutputState(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/DiodeBlock;getDelay(Lnet/minecraft/block/state/BlockState;)I")
    )
    private int kisde$updateStateDelay(DiodeBlock self, BlockState state, World worldIn, BlockPos pos, BlockState origState) {
        return kisde$terracottaRepeaterDelay(state, worldIn, pos, this.getDelay(state));
    }
}
