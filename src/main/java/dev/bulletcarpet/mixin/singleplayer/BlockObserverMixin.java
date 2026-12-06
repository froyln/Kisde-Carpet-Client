package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockObserver;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockObserver.class)
public abstract class BlockObserverMixin {
    @Inject(
            method = "updateNeighborsInFront(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$observersDoNonUpdate(World worldIn, BlockPos pos, IBlockState state, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.observersDoNonUpdate) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "startSignal(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;scheduleUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;I)V")
    )
    private void kisde$observerPoweredTerracotta(World world, BlockPos pos, Block blockIn, int delay, IBlockState state, World origWorld, BlockPos origPos) {
        int actualDelay = delay;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.observerPoweredTerracotta) {
            EnumFacing facing = state.getValue(BlockDirectional.FACING);
            BlockPos behind = pos.offset(facing.getOpposite());
            IBlockState behindState = world.getBlockState(behind);
            Block behindBlock = behindState.getBlock();
            if (behindBlock == Blocks.STAINED_HARDENED_CLAY) {
                actualDelay = behindBlock.getMetaFromState(behindState);
                if (actualDelay == 0) {
                    actualDelay = 100;
                }
            }
        }
        world.scheduleUpdate(pos, blockIn, actualDelay);
    }

    @Inject(method = "getStateFromMeta(I)Lnet/minecraft/block/state/IBlockState;", at = @At("RETURN"), cancellable = true)
    private void kisde$setBlockCanPlaceLitObservers(int meta, CallbackInfoReturnable<IBlockState> cir) {
        if (SingleplayerCarpetSettings.setBlockCanPlaceLitObservers && (meta & 8) != 0) {
            IBlockState state = cir.getReturnValue();
            if (state != null) {
                cir.setReturnValue(state.withProperty(BlockObserver.POWERED, Boolean.TRUE));
            }
        }
    }
}
