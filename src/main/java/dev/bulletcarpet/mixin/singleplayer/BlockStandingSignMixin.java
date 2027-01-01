package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StandingSignBlock.class)
public abstract class BlockStandingSignMixin {
    @Inject(
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("TAIL")
    )
    private void kisde$signComparatorDisplay(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.signComparatorDisplay
                || worldIn.getBlockState(pos.down()).getBlock() != Blocks.EMERALD_BLOCK) {
            return;
        }
        BlockEntity tile = worldIn.getBlockEntity(pos);
        if (tile instanceof SignBlockEntity) {
            SignBlockEntity sign = (SignBlockEntity) tile;
            int signal = 0;
            for (Direction facing : Direction.values()) {
                signal = Math.max(signal, worldIn.getSignal(pos.offset(facing), facing));
            }
            String text = Integer.toString(signal);
            String current = sign.lines[0] != null ? sign.lines[0].getString() : "";
            if (!text.equals(current)) {
                sign.lines[0] = new LiteralText(text);
                sign.lines[1] = new LiteralText("0x" + Integer.toHexString(signal));
                sign.markDirty();
                worldIn.notifyBlockChanged(pos, state, state, 3);
            }
        }
    }
}
