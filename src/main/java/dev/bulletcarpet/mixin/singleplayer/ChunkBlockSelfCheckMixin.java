package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Chunk.class)
public abstract class ChunkBlockSelfCheckMixin {
    @Shadow
    @Final
    private World world;

    @Redirect(
            method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/state/IBlockState;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;breakBlock(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V")
    )
    private void kisde$skipBreakBlock(Block block, World worldIn, BlockPos pos, IBlockState state) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.disableBlockSelfChecks) {
            block.breakBlock(worldIn, pos, state);
        }
    }

    @Redirect(
            method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/state/IBlockState;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;onBlockAdded(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V")
    )
    private void kisde$skipOnBlockAdded(Block block, World worldIn, BlockPos pos, IBlockState state) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.disableBlockSelfChecks) {
            block.onBlockAdded(worldIn, pos, state);
        }
    }
}
