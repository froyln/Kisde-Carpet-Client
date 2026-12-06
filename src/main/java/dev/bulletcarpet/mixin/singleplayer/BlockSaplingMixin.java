package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(BlockSapling.class)
public abstract class BlockSaplingMixin {
    @Inject(
            method = "generateTree(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Ljava/util/Random;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$desertShrubs(World worldIn, BlockPos pos, IBlockState state, Random rand, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.desertShrubs) {
            return;
        }
        if (worldIn.getBiome(pos).getTemperature(pos) < 1.5F) {
            return;
        }
        for (BlockPos check : BlockPos.getAllInBoxMutable(pos.add(-4, -2, -4), pos.add(4, 2, 4))) {
            if (worldIn.getBlockState(check).getMaterial() == Material.WATER) {
                return;
            }
        }
        worldIn.setBlockState(pos, Blocks.DEADBUSH.getDefaultState(), 3);
        ci.cancel();
    }
}
