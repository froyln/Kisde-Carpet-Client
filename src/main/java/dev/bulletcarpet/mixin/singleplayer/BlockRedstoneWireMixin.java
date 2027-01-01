package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RedstoneWireBlock.class)
public abstract class BlockRedstoneWireMixin {
    @Inject(
            method = "shouldConnectTo(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/util/math/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void kisde$redstoneOreRedirectsDust(BlockState blockState, Direction side,
                                                       CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetServer.getActiveServer() != null
                && SingleplayerCarpetSettings.redstoneOreRedirectsDust
                && blockState != null) {
            Block b = blockState.getBlock();
            if (b == Blocks.REDSTONE_ORE || b == Blocks.LIT_REDSTONE_ORE) {
                cir.setReturnValue(Boolean.TRUE);
            }
        }
    }
}
