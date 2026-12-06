package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.AutoCraftingDropperHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockDropper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockDropper.class)
public abstract class BlockDropperMixin extends BlockDispenser {
    @Inject(method = "dispense(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$autoCraftingDropper(World worldIn, BlockPos pos, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.autoCraftingDropper
                && AutoCraftingDropperHelper.tryAutoCraft(worldIn, pos)) {
            ci.cancel();
        }
    }

    @Override
    public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.autoCraftingDropper) {
            int out = AutoCraftingDropperHelper.getComparatorOutput(worldIn, pos);
            if (out >= 0) {
                return out;
            }
        }
        return super.getComparatorInputOverride(blockState, worldIn, pos);
    }
}
