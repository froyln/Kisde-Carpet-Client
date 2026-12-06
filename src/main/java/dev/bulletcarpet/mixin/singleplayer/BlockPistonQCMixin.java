package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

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
}
