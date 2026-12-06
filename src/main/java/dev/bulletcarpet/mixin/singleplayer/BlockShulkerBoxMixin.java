package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockShulkerBox.class)
public abstract class BlockShulkerBoxMixin {
    @Redirect(
            method = "onBlockActivated(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;collidesWithAnyBlock(Lnet/minecraft/util/math/AxisAlignedBB;)Z")
    )
    private boolean kisde$openShulkerForcibly(World world, AxisAlignedBB aabb, World worldIn, BlockPos pos,
                                              IBlockState state, EntityPlayer playerIn, EnumHand hand,
                                              EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.creativeOpenContainerForcibly
                && playerIn.isCreative()) {
            return false;
        }
        return world.collidesWithAnyBlock(aabb);
    }

    @Redirect(
            method = "breakBlock(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;setTagCompound(Lnet/minecraft/nbt/NBTTagCompound;)V")
    )
    private void kisde$stackableEmptyShulker(ItemStack stack, NBTTagCompound compound,
                                             World worldIn, BlockPos pos, IBlockState state) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && (SingleplayerCarpetSettings.stackableEmptyShulkerBoxes
                || SingleplayerCarpetSettings.stackableShulkersPlayerInventory)
                && compound != null
                && compound.hasKey("BlockEntityTag", 10)
                && compound.getCompoundTag("BlockEntityTag").getSize() == 0) {
            return;
        }
        stack.setTagCompound(compound);
    }
}
