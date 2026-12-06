package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockSignComparatorMixin {
    @Inject(method = "hasComparatorInputOverride(Lnet/minecraft/block/state/IBlockState;)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$signHasComparator(IBlockState state, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof BlockSign
                && SingleplayerCarpetServer.getActiveServer() != null
                && SingleplayerCarpetSettings.signComparatorOutput) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(
            method = "getComparatorInputOverride(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$signComparatorSignal(IBlockState blockState, World worldIn, BlockPos pos,
                                            CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof BlockSign)
                || !SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.signComparatorOutput) {
            return;
        }
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileEntitySign) {
            ITextComponent[] lines = ((TileEntitySign) te).signText;
            if (lines != null && lines.length > 0 && lines[0] != null) {
                try {
                    int value = Integer.parseInt(lines[0].getUnformattedText().trim());
                    if (value >= 0 && value <= 15) {
                        cir.setReturnValue(value);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}
