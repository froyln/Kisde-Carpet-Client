package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PumpkinBlock.class)
public abstract class BlockPumpkinMixin {
    @Redirect(
            method = "canBePlaced(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/BlockState;isFullBlock()Z")
    )
    private boolean kisde$relaxedPumpkinPlacement(BlockState state, World worldIn, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForWorld(worldIn)
                && SingleplayerCarpetSettings.relaxedBlockPlacement) {
            return true;
        }
        return state.isFullBlock();
    }
}
