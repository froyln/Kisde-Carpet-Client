package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockBedrockMixin {
    @Inject(
            method = "dropBlockAsItemWithChance(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;FI)V",
            at = @At("HEAD")
    )
    private void kisde$bedrockDropsAsItem(World worldIn, BlockPos pos, IBlockState state, float chance,
                                          int fortune, CallbackInfo ci) {
        if ((Object) this == Blocks.BEDROCK
                && SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.bedrockDropsAsItem
                && worldIn.getGameRules().getBoolean("doTileDrops")) {
            Block.spawnAsEntity(worldIn, pos, new ItemStack(Blocks.BEDROCK));
        }
    }

    @Inject(
            method = "spawnAsEntity(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void kisde$carefulBreakCollect(World worldIn, BlockPos pos, ItemStack stack, CallbackInfo ci) {
        if (stack != null && !stack.isEmpty() && CarefulDropHelper.collectBlockDrop(worldIn, stack)) {
            ci.cancel();
        }
    }
}
