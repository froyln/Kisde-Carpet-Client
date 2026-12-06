package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockRedstoneWire.class)
public abstract class BlockRedstoneWireMixin {
    @Inject(
            method = "canConnectTo(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/EnumFacing;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void kisde$redstoneOreRedirectsDust(IBlockState blockState, EnumFacing side,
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
