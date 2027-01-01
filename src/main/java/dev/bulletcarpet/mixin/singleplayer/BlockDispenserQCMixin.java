package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DispenserBlock.class)
public abstract class BlockDispenserQCMixin {
    @Redirect(
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;hasNeighborSignal(Lnet/minecraft/util/math/BlockPos;)Z", ordinal = 1)
    )
    private boolean kisde$dispenserQuasiConnectivity(World world, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && !SingleplayerCarpetSettings.quasiConnectivity) {
            return false;
        }
        return world.hasNeighborSignal(pos);
    }

    @Redirect(
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;I)Z")
    )
    private boolean kisde$dispenserBlockStateSyncing(World world, BlockPos pos, BlockState state, int flags) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.blockStateSyncing && flags == 4) {
            return world.setBlockState(pos, state, 2);
        }
        return world.setBlockState(pos, state, flags);
    }
}
