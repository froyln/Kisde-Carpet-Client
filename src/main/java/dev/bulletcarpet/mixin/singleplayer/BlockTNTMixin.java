package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.TntBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TntBlock.class)
public abstract class BlockTNTMixin {
    @Redirect(
            method = "onAdded(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;hasNeighborSignal(Lnet/minecraft/util/math/BlockPos;)Z")
    )
    private boolean kisde$tntDoNotUpdate(World world, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world) && SingleplayerCarpetSettings.TNTDoNotUpdate) {
            return false;
        }
        return world.hasNeighborSignal(pos);
    }

    @Inject(
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$duplicationFixMovingTNT(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.duplicationFixMovingTNT
                && SingleplayerMixinState.PISTON_DUPE_FIX_LOCATIONS.contains(pos)) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;hasNeighborSignal(Lnet/minecraft/util/math/BlockPos;)Z")
    )
    private boolean kisde$tntDoesNotPrime(World world, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world) && SingleplayerCarpetSettings.TNTdoesNotPrime) {
            return false;
        }
        return world.hasNeighborSignal(pos);
    }
}
