package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.SignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockSignComparatorMixin {
    @Inject(method = "isAnalogSignalSource(Lnet/minecraft/block/state/BlockState;)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$signHasComparator(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof SignBlock
                && SingleplayerCarpetServer.getActiveServer() != null
                && SingleplayerCarpetSettings.signComparatorOutput) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(
            method = "getAnalogSignal(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$signComparatorSignal(BlockState blockState, World worldIn, BlockPos pos,
                                            CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof SignBlock)
                || !SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.signComparatorOutput) {
            return;
        }
        BlockEntity te = worldIn.getBlockEntity(pos);
        if (te instanceof SignBlockEntity) {
            Text[] lines = ((SignBlockEntity) te).lines;
            if (lines != null && lines.length > 0 && lines[0] != null) {
                try {
                    int value = Integer.parseInt(lines[0].getString().trim());
                    if (value >= 0 && value <= 15) {
                        cir.setReturnValue(value);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}
