package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ObserverBlock.class)
public abstract class BlockObserverMixin {
    @Inject(
            method = "updateNeighbors(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$observersDoNonUpdate(World worldIn, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.observersDoNonUpdate) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "update(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;scheduleTick(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;I)V")
    )
    private void kisde$observerPoweredTerracotta(World world, BlockPos pos, Block blockIn, int delay, BlockState state, World origWorld, BlockPos origPos) {
        int actualDelay = delay;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.observerPoweredTerracotta) {
            Direction facing = state.get(FacingBlock.FACING);
            BlockPos behind = pos.offset(facing.getOpposite());
            BlockState behindState = world.getBlockState(behind);
            Block behindBlock = behindState.getBlock();
            if (behindBlock == Blocks.STAINED_HARDENED_CLAY) {
                actualDelay = behindBlock.getMetadataFromState(behindState);
                if (actualDelay == 0) {
                    actualDelay = 100;
                }
            }
        }
        world.scheduleTick(pos, blockIn, actualDelay);
    }

    @Inject(method = "getStateFromMetadata(I)Lnet/minecraft/block/state/BlockState;", at = @At("RETURN"), cancellable = true)
    private void kisde$setBlockCanPlaceLitObservers(int meta, CallbackInfoReturnable<BlockState> cir) {
        if (SingleplayerCarpetSettings.setBlockCanPlaceLitObservers && (meta & 8) != 0) {
            BlockState state = cir.getReturnValue();
            if (state != null) {
                cir.setReturnValue(state.set(ObserverBlock.POWERED, Boolean.TRUE));
            }
        }
    }
}
