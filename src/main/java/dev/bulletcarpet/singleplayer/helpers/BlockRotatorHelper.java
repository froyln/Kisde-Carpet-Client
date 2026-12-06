package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockGlazedTerracotta;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockObserver;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockRail;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneComparator;
import net.minecraft.block.BlockRedstoneRepeater;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class BlockRotatorHelper {
    private BlockRotatorHelper() {
    }

    public static boolean isHoldingCactus(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        Item cactusItem = Item.getItemFromBlock(Blocks.CACTUS);
        ItemStack main = player.getHeldItemMainhand();
        if (!main.isEmpty() && main.getItem() == cactusItem) {
            return true;
        }
        ItemStack off = player.getHeldItemOffhand();
        return !off.isEmpty() && off.getItem() == cactusItem;
    }

    public static boolean flipBlockWithCactus(World world, BlockPos pos, IBlockState state,
                                              EntityPlayer player, EnumFacing side) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world)
                || !SingleplayerCarpetSettings.flippinCactus
                || !player.capabilities.allowEdit
                || !isHoldingCactus(player)) {
            return false;
        }
        Block block = state.getBlock();
        IBlockState newState = null;

        if (block instanceof BlockGlazedTerracotta
                || block instanceof BlockRedstoneRepeater
                || block instanceof BlockRedstoneComparator
                || block instanceof BlockFenceGate) {
            newState = state.withRotation(Rotation.CLOCKWISE_90);
        } else if (block instanceof BlockObserver || block instanceof BlockDispenser) {
            EnumFacing facing = state.getValue(BlockDirectional.FACING);
            newState = state.withProperty(BlockDirectional.FACING, facing.getOpposite());
        } else if (block instanceof BlockPistonBase) {
            if (!state.getValue(BlockPistonBase.EXTENDED)) {
                EnumFacing facing = state.getValue(BlockDirectional.FACING);
                newState = state.withProperty(BlockDirectional.FACING, facing.getOpposite());
            }
        } else if (block instanceof BlockHopper) {
            EnumFacing facing = state.getValue(BlockHopper.FACING);
            if (facing != EnumFacing.DOWN) {
                newState = state.withProperty(BlockHopper.FACING, facing.rotateY());
            }
        } else if (block instanceof BlockStairs) {
            if (side == EnumFacing.UP || side == EnumFacing.DOWN) {
                BlockStairs.EnumHalf half = state.getValue(BlockStairs.HALF);
                newState = state.withProperty(BlockStairs.HALF,
                        half == BlockStairs.EnumHalf.TOP ? BlockStairs.EnumHalf.BOTTOM : BlockStairs.EnumHalf.TOP);
            } else {
                newState = state.withRotation(Rotation.CLOCKWISE_90);
            }
        } else if (block instanceof BlockSlab && !((BlockSlab) block).isDouble()) {
            BlockSlab.EnumBlockHalf half = state.getValue(BlockSlab.HALF);
            newState = state.withProperty(BlockSlab.HALF,
                    half == BlockSlab.EnumBlockHalf.TOP ? BlockSlab.EnumBlockHalf.BOTTOM : BlockSlab.EnumBlockHalf.TOP);
        } else if (block instanceof BlockTrapDoor) {
            BlockTrapDoor.DoorHalf half = state.getValue(BlockTrapDoor.HALF);
            newState = state.withProperty(BlockTrapDoor.HALF,
                    half == BlockTrapDoor.DoorHalf.TOP ? BlockTrapDoor.DoorHalf.BOTTOM : BlockTrapDoor.DoorHalf.TOP);
        } else if (block instanceof BlockRail) {
            newState = state.withRotation(Rotation.CLOCKWISE_90);
        } else if (block instanceof BlockHorizontal) {
            newState = state.withRotation(Rotation.CLOCKWISE_90);
        }

        if (newState == null || newState.equals(state)) {
            return false;
        }
        world.setBlockState(pos, newState, 2 | 16);
        return true;
    }
}
