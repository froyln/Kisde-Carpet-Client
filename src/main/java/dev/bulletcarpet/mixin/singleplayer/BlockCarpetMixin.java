package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CarpetBlock.class)
public abstract class BlockCarpetMixin {
    @Inject(
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$duplicationFixMovingCarpets(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.duplicationFixMovingCarpets
                && SingleplayerMixinState.PISTON_DUPE_FIX_LOCATIONS.contains(pos)) {
            ci.cancel();
        }
    }
}
