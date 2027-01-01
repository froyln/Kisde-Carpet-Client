package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ShulkerBoxBlock.class)
public abstract class BlockShulkerBoxMixin {
    @Redirect(
            method = "use(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/Direction;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getCollisions(Lnet/minecraft/util/math/Box;)Z")
    )
    private boolean kisde$openShulkerForcibly(World world, Box aabb, World worldIn, BlockPos pos,
                                              BlockState state, PlayerEntity playerIn, InteractionHand hand,
                                              Direction facing, float hitX, float hitY, float hitZ) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.creativeOpenContainerForcibly
                && playerIn.isCreative()) {
            return false;
        }
        return world.getCollisions(aabb);
    }

    @Redirect(
            method = "onRemoved(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;setNbt(Lnet/minecraft/nbt/NbtCompound;)V")
    )
    private void kisde$stackableEmptyShulker(ItemStack stack, NbtCompound compound,
                                             World worldIn, BlockPos pos, BlockState state) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && (SingleplayerCarpetSettings.stackableEmptyShulkerBoxes
                || SingleplayerCarpetSettings.stackableShulkersPlayerInventory)
                && compound != null
                && compound.contains("BlockEntityTag", 10)
                && compound.getCompound("BlockEntityTag").getSize() == 0) {
            return;
        }
        stack.setNbt(compound);
    }
}
