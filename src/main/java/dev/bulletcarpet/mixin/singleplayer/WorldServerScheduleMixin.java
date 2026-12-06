package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldServer.class)
public abstract class WorldServerScheduleMixin {
    @Inject(
            method = "updateBlockTick(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$instantScheduling(BlockPos pos, Block blockIn, int delay, int priority, CallbackInfo ci) {
        World self = (World) (Object) this;
        if (delay <= 0
                && SingleplayerCarpetSettings.isActiveForServerWorld(self)
                && SingleplayerCarpetSettings.instantScheduling
                && self.isBlockLoaded(pos)) {
            IBlockState state = self.getBlockState(pos);
            if (state.getBlock() == blockIn) {
                blockIn.updateTick(self, pos, state, self.rand);
                ci.cancel();
            }
        }
    }
}
