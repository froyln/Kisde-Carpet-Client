package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InfestedBlock.class)
public abstract class BlockSilverfishMixin {
    @Inject(
            method = "dropItems(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;FI)V",
            at = @At("TAIL")
    )
    private void kisde$silverFishDropGravel(World worldIn, BlockPos pos, BlockState state, float chance,
                                            int fortune, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.silverFishDropGravel
                && worldIn.getGameRules().getBoolean("doTileDrops")) {
            Block.dropItem(worldIn, pos, new ItemStack(Blocks.GRAVEL));
        }
    }
}
