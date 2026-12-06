package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockHopper.class)
public abstract class BlockHopperMixin {
    @Redirect(
            method = "updateState(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z")
    )
    private boolean kisde$hopperBlockStateSyncing(World world, BlockPos pos, IBlockState state, int flags) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.blockStateSyncing && flags == 4) {
            return world.setBlockState(pos, state, 2);
        }
        return world.setBlockState(pos, state, flags);
    }
}
