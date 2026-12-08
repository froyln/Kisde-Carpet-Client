package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockStandingSign.class)
public abstract class BlockStandingSignMixin {
    @Inject(
            method = "neighborChanged(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("TAIL")
    )
    private void kisde$signComparatorDisplay(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.signComparatorDisplay
                || worldIn.getBlockState(pos.down()).getBlock() != Blocks.EMERALD_BLOCK) {
            return;
        }
        TileEntity tile = worldIn.getTileEntity(pos);
        if (tile instanceof TileEntitySign) {
            TileEntitySign sign = (TileEntitySign) tile;
            int signal = 0;
            for (EnumFacing facing : EnumFacing.values()) {
                signal = Math.max(signal, worldIn.getRedstonePower(pos.offset(facing), facing));
            }
            String text = Integer.toString(signal);
            String current = sign.signText[0] != null ? sign.signText[0].getUnformattedText() : "";
            if (!text.equals(current)) {
                sign.signText[0] = new TextComponentString(text);
                sign.signText[1] = new TextComponentString("0x" + Integer.toHexString(signal));
                sign.markDirty();
                worldIn.notifyBlockUpdate(pos, state, state, 3);
            }
        }
    }
}
