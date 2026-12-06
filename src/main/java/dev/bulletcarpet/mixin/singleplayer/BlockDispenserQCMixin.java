package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockDispenser;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockDispenser.class)
public abstract class BlockDispenserQCMixin {
    @Redirect(
            method = "neighborChanged(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isBlockPowered(Lnet/minecraft/util/math/BlockPos;)Z", ordinal = 1)
    )
    private boolean kisde$dispenserQuasiConnectivity(World world, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && !SingleplayerCarpetSettings.quasiConnectivity) {
            return false;
        }
        return world.isBlockPowered(pos);
    }
}
