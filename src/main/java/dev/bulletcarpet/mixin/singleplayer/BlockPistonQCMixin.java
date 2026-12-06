package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.state.BlockPistonStructureHelper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BlockPistonBase.class)
public abstract class BlockPistonQCMixin {
    @Redirect(
            method = "shouldBeExtended(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isSidePowered(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z", ordinal = 1)
    )
    private boolean kisde$pistonQuasiConnectivity(World world, BlockPos pos, EnumFacing side) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && !SingleplayerCarpetSettings.quasiConnectivity) {
            return false;
        }
        return world.isSidePowered(pos, side);
    }

    @Inject(
            method = "checkForMove(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;addBlockEvent(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V", ordinal = 1)
    )
    private void kisde$doubleRetraction(World worldIn, BlockPos pos, IBlockState state, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.doubleRetraction) {
            worldIn.setBlockState(pos, state.withProperty(BlockPistonBase.EXTENDED, Boolean.FALSE), 2);
        }
    }

    @Redirect(
            method = "doMove(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;Z)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/BlockPistonStructureHelper;getBlocksToMove()Ljava/util/List;")
    )
    private List<BlockPos> kisde$trackMovingBlocks(BlockPistonStructureHelper helper, World worldIn, BlockPos pos, EnumFacing direction, boolean extending) {
        List<BlockPos> blocks = helper.getBlocksToMove();
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && (SingleplayerCarpetSettings.duplicationFixMovingTNT
                || SingleplayerCarpetSettings.duplicationFixMovingRail
                || SingleplayerCarpetSettings.duplicationFixMovingCarpets)) {
            SingleplayerMixinState.PISTON_DUPE_FIX_LOCATIONS.addAll(blocks);
        }
        return blocks;
    }

    @Inject(
            method = "doMove(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;Z)Z",
            at = @At("RETURN")
    )
    private void kisde$clearMovingBlocks(World worldIn, BlockPos pos, EnumFacing direction, boolean extending, CallbackInfoReturnable<Boolean> cir) {
        SingleplayerMixinState.PISTON_DUPE_FIX_LOCATIONS.clear();
    }
}
