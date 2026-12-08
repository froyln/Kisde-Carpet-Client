package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockEndRod;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockGlazedTerracotta;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockObserver;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneDiode;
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
                                              EntityPlayer player, EnumFacing side,
                                              float hitX, float hitY, float hitZ) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world)
                || !SingleplayerCarpetSettings.flippinCactus
                || !player.capabilities.allowEdit
                || !isHoldingCactus(player)) {
            return false;
        }
        Block block = state.getBlock();
        IBlockState newState = null;

        if (block instanceof BlockGlazedTerracotta
                || block instanceof BlockRedstoneDiode
                || block instanceof BlockRailBase
                || block instanceof BlockTrapDoor
                || block instanceof BlockLever
                || block instanceof BlockFenceGate) {
            newState = block.withRotation(state, Rotation.CLOCKWISE_90);
        } else if (block instanceof BlockObserver || block instanceof BlockEndRod) {
            EnumFacing facing = state.getValue(BlockDirectional.FACING);
            newState = state.withProperty(BlockDirectional.FACING, facing.getOpposite());
        } else if (block instanceof BlockDispenser) {
            EnumFacing facing = state.getValue(BlockDispenser.FACING);
            newState = state.withProperty(BlockDispenser.FACING, facing.getOpposite());
        } else if (block instanceof BlockPistonBase) {
            if (!state.getValue(BlockPistonBase.EXTENDED)) {
                EnumFacing facing = state.getValue(BlockDirectional.FACING);
                newState = state.withProperty(BlockDirectional.FACING, facing.getOpposite());
            }
        } else if (block instanceof BlockSlab) {
            if (!((BlockSlab) block).isDouble()) {
                BlockSlab.EnumBlockHalf half = state.getValue(BlockSlab.HALF);
                newState = state.withProperty(BlockSlab.HALF,
                        half == BlockSlab.EnumBlockHalf.TOP ? BlockSlab.EnumBlockHalf.BOTTOM : BlockSlab.EnumBlockHalf.TOP);
            }
        } else if (block instanceof BlockHopper) {
            EnumFacing facing = state.getValue(BlockHopper.FACING);
            if (facing != EnumFacing.DOWN) {
                newState = state.withProperty(BlockHopper.FACING, facing.rotateY());
            }
        } else if (block instanceof BlockStairs) {
            if ((side == EnumFacing.UP && hitY == 1.0F) || (side == EnumFacing.DOWN && hitY == 0.0F)) {
                BlockStairs.EnumHalf half = state.getValue(BlockStairs.HALF);
                newState = state.withProperty(BlockStairs.HALF,
                        half == BlockStairs.EnumHalf.TOP ? BlockStairs.EnumHalf.BOTTOM : BlockStairs.EnumHalf.TOP);
            } else {
                boolean turnRight;
                if (side == EnumFacing.NORTH) {
                    turnRight = hitX <= 0.5F;
                } else if (side == EnumFacing.SOUTH) {
                    turnRight = !(hitX <= 0.5F);
                } else if (side == EnumFacing.EAST) {
                    turnRight = hitZ <= 0.5F;
                } else if (side == EnumFacing.WEST) {
                    turnRight = !(hitZ <= 0.5F);
                } else {
                    return false;
                }
                newState = block.withRotation(state, turnRight ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90);
            }
        }

        if (newState == null || newState.equals(state)) {
            return false;
        }
        world.setBlockState(pos, newState, 2 | 16);
        world.markBlockRangeForRenderUpdate(pos, pos);
        return true;
    }
}
