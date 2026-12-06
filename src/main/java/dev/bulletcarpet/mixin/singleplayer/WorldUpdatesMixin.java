package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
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

@Mixin(World.class)
public abstract class WorldUpdatesMixin {

    @Inject(method = "notifyNeighborsOfStateChange(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Z)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipNotifyNeighbors(BlockPos pos, Block blockType, boolean updateObservers, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
        }
    }

    @Inject(method = "notifyNeighborsOfStateExcept(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/EnumFacing;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipNotifyNeighborsExcept(BlockPos pos, Block blockType, EnumFacing skipSide, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
        }
    }

    @Inject(method = "updateObservingBlocksAt(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipObserverUpdates(BlockPos pos, Block blockType, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
        }
    }

    @Inject(method = "updateComparatorOutputLevel(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipComparatorUpdates(BlockPos pos, Block blockIn, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
        }
    }

    @Inject(method = "isSpawnChunk(II)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$disableSpawnChunks(int x, int z, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.disableSpawnChunks) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Redirect(
            method = "neighborChanged(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/IBlockState;neighborChanged(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V")
    )
    private void kisde$updateSuppressionGuard(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        boolean active = SingleplayerCarpetSettings.isActiveForServerWorld(world);
        if (active && SingleplayerCarpetSettings.oreUpdateSuppressor && state.getBlock() == Blocks.EMERALD_ORE) {
            if (!SingleplayerCarpetSettings.updateSuppressionCrashFix) {
                throw new StackOverflowError("oreUpdateSuppressor");
            }
            if (SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
                SingleplayerMixinState.LOGGER.info("Update suppression triggered by emerald ore at {}", pos);
            }
            return;
        }
        if (!active || !SingleplayerCarpetSettings.updateSuppressionCrashFix) {
            state.neighborChanged(world, pos, blockIn, fromPos);
            return;
        }
        try {
            state.neighborChanged(world, pos, blockIn, fromPos);
        } catch (StackOverflowError e) {
            if (SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
                SingleplayerMixinState.LOGGER.info("Update suppression caught at {}", pos);
            } else {
                SingleplayerMixinState.LOGGER.warn("Update suppression caught at {}", pos, e);
            }
        }
    }
}
