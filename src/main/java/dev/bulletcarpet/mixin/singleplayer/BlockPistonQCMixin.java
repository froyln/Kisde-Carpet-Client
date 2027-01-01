package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.piston.PistonMoveStructureResolver;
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

import java.util.List;

@Mixin(PistonBaseBlock.class)
public abstract class BlockPistonQCMixin {
    @Redirect(
            method = "shouldExtend(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;hasSignal(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z", ordinal = 1)
    )
    private boolean kisde$pistonQuasiConnectivity(World world, BlockPos pos, Direction side) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && !SingleplayerCarpetSettings.quasiConnectivity) {
            return false;
        }
        return world.hasSignal(pos, side);
    }

    @Inject(
            method = "checkExtended(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;addBlockEvent(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V", ordinal = 1)
    )
    private void kisde$doubleRetraction(World worldIn, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.doubleRetraction) {
            worldIn.setBlockState(pos, state.set(PistonBaseBlock.EXTENDED, Boolean.FALSE), 2);
        }
    }

    @Redirect(
            method = "move(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;Z)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/piston/PistonMoveStructureResolver;getToMove()Ljava/util/List;")
    )
    private List<BlockPos> kisde$trackMovingBlocks(PistonMoveStructureResolver helper, World worldIn, BlockPos pos, Direction direction, boolean extending) {
        List<BlockPos> blocks = helper.getToMove();
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && (SingleplayerCarpetSettings.duplicationFixMovingTNT
                || SingleplayerCarpetSettings.duplicationFixMovingRail
                || SingleplayerCarpetSettings.duplicationFixMovingCarpets)) {
            SingleplayerMixinState.PISTON_DUPE_FIX_LOCATIONS.addAll(blocks);
        }
        return blocks;
    }

    @Inject(
            method = "move(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;Z)Z",
            at = @At("RETURN")
    )
    private void kisde$clearMovingBlocks(World worldIn, BlockPos pos, Direction direction, boolean extending, CallbackInfoReturnable<Boolean> cir) {
        SingleplayerMixinState.PISTON_DUPE_FIX_LOCATIONS.clear();
    }
}
