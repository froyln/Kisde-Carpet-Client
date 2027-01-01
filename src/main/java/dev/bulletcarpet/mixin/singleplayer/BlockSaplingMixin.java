package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Blocks;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(SaplingBlock.class)
public abstract class BlockSaplingMixin {
    @Inject(
            method = "grow(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Ljava/util/Random;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$desertShrubs(World worldIn, BlockPos pos, BlockState state, Random rand, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.desertShrubs) {
            return;
        }
        if (worldIn.getBiome(pos).getTemperature(pos) < 1.5F) {
            return;
        }
        for (BlockPos check : BlockPos.iterateRegionMutable(pos.add(-4, -2, -4), pos.add(4, 2, 4))) {
            if (worldIn.getBlockState(check).getMaterial() == Material.WATER) {
                return;
            }
        }
        worldIn.setBlockState(pos, Blocks.DEADBUSH.defaultState(), 3);
        ci.cancel();
    }
}
