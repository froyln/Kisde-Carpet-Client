package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.DiodeBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.EndRodBlock;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.GlazedTerracottaBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class BlockRotatorHelper {
    private BlockRotatorHelper() {
    }

    public static boolean isHoldingCactus(PlayerEntity player) {
        if (player == null) {
            return false;
        }
        Item cactusItem = Item.byBlock(Blocks.CACTUS);
        ItemStack main = player.getItemInMainHand();
        if (!main.isEmpty() && main.getItem() == cactusItem) {
            return true;
        }
        ItemStack off = player.getItemInOffHand();
        return !off.isEmpty() && off.getItem() == cactusItem;
    }

    public static boolean flipBlockWithCactus(World world, BlockPos pos, BlockState state,
                                              PlayerEntity player, Direction side,
                                              float hitX, float hitY, float hitZ) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world)
                || !SingleplayerCarpetSettings.flippinCactus
                || !player.abilities.canModifyWorld
                || !isHoldingCactus(player)) {
            return false;
        }
        Block block = state.getBlock();
        BlockState newState = null;

        if (block instanceof GlazedTerracottaBlock
                || block instanceof DiodeBlock
                || block instanceof AbstractRailBlock
                || block instanceof TrapdoorBlock
                || block instanceof LeverBlock
                || block instanceof FenceGateBlock) {
            newState = block.rotate(state, BlockRotation.CLOCKWISE_90);
        } else if (block instanceof ObserverBlock || block instanceof EndRodBlock) {
            Direction facing = state.get(FacingBlock.FACING);
            newState = state.set(FacingBlock.FACING, facing.getOpposite());
        } else if (block instanceof DispenserBlock) {
            Direction facing = state.get(DispenserBlock.FACING);
            newState = state.set(DispenserBlock.FACING, facing.getOpposite());
        } else if (block instanceof PistonBaseBlock) {
            if (!state.get(PistonBaseBlock.EXTENDED)) {
                Direction facing = state.get(FacingBlock.FACING);
                newState = state.set(FacingBlock.FACING, facing.getOpposite());
            }
        } else if (block instanceof SlabBlock) {
            if (!((SlabBlock) block).isDouble()) {
                SlabBlock.Half half = state.get(SlabBlock.HALF);
                newState = state.set(SlabBlock.HALF,
                        half == SlabBlock.Half.TOP ? SlabBlock.Half.BOTTOM : SlabBlock.Half.TOP);
            }
        } else if (block instanceof HopperBlock) {
            Direction facing = state.get(HopperBlock.FACING);
            if (facing != Direction.DOWN) {
                newState = state.set(HopperBlock.FACING, facing.clockwiseY());
            }
        } else if (block instanceof StairsBlock) {
            if ((side == Direction.UP && hitY == 1.0F) || (side == Direction.DOWN && hitY == 0.0F)) {
                StairsBlock.Half half = state.get(StairsBlock.HALF);
                newState = state.set(StairsBlock.HALF,
                        half == StairsBlock.Half.TOP ? StairsBlock.Half.BOTTOM : StairsBlock.Half.TOP);
            } else {
                boolean turnRight;
                if (side == Direction.NORTH) {
                    turnRight = hitX <= 0.5F;
                } else if (side == Direction.SOUTH) {
                    turnRight = !(hitX <= 0.5F);
                } else if (side == Direction.EAST) {
                    turnRight = hitZ <= 0.5F;
                } else if (side == Direction.WEST) {
                    turnRight = !(hitZ <= 0.5F);
                } else {
                    return false;
                }
                newState = block.rotate(state, turnRight ? BlockRotation.COUNTERCLOCKWISE_90 : BlockRotation.CLOCKWISE_90);
            }
        }

        if (newState == null || newState.equals(state)) {
            return false;
        }
        world.setBlockState(pos, newState, 2 | 16);
        world.notifyRegionChanged(pos, pos);
        return true;
    }
}
