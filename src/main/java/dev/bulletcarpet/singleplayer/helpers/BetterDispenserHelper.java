package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtils;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public final class BetterDispenserHelper {
    private static boolean registered = false;

    private BetterDispenserHelper() {
    }

    private static EnumFacing rotateClockwiseRelative(EnumFacing face, EnumFacing sourceFace) {
        face = face.rotateAround(sourceFace.getAxis());
        if (sourceFace.getIndex() % 2 == 0) {
            face = face.rotateAround(sourceFace.getAxis());
            face = face.rotateAround(sourceFace.getAxis());
        }
        return face;
    }

    public static void register() {
        if (registered || !Bootstrap.isRegistered()) {
            return;
        }
        registered = true;

        final IBehaviorDispenseItem prevCactus = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Item.getItemFromBlock(Blocks.CACTUS));
        final BehaviorDefaultDispenseItem defaultDispense = new BehaviorDefaultDispenseItem();
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(Item.getItemFromBlock(Blocks.CACTUS), new IBehaviorDispenseItem() {
            @Override
            public ItemStack dispense(IBlockSource source, ItemStack stack) {
                World world = source.getWorld();
                if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.rotatorBlock) {
                    return prevCactus != null ? prevCactus.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                EnumFacing sourceFace = source.getBlockState().getValue(BlockDispenser.FACING);
                BlockPos blockpos = source.getBlockPos().offset(sourceFace);
                IBlockState state = world.getBlockState(blockpos);
                Block block = state.getBlock();
                if (block instanceof BlockDispenser) {
                    EnumFacing face = rotateClockwiseRelative(state.getValue(BlockDispenser.FACING), sourceFace);
                    world.setBlockState(blockpos, state.withProperty(BlockDispenser.FACING, face), 3);
                } else if (block instanceof BlockDirectional) {
                    if (!(block instanceof BlockPistonBase) || !state.getValue(BlockPistonBase.EXTENDED)) {
                        if (!(block instanceof BlockPistonExtension)) {
                            EnumFacing face = rotateClockwiseRelative(state.getValue(BlockDirectional.FACING), sourceFace);
                            world.setBlockState(blockpos, state.withProperty(BlockDirectional.FACING, face), 3);
                        }
                    }
                } else if (block instanceof BlockHorizontal
                        && !(block instanceof BlockBed)
                        && !(block instanceof BlockDoor)
                        && !(block instanceof BlockChest)) {
                    if (sourceFace.getIndex() <= 1) {
                        EnumFacing face = rotateClockwiseRelative(state.getValue(BlockHorizontal.FACING), sourceFace);
                        world.setBlockState(blockpos, state.withProperty(BlockHorizontal.FACING, face), 3);
                    }
                }
                world.neighborChanged(blockpos, block, source.getBlockPos());
                world.playEvent(1000, source.getBlockPos(), 0);
                return stack;
            }
        });

        final IBehaviorDispenseItem prevBottle = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.GLASS_BOTTLE);
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(Items.GLASS_BOTTLE, new IBehaviorDispenseItem() {
            @Override
            public ItemStack dispense(IBlockSource source, ItemStack stack) {
                World world = source.getWorld();
                if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.dispenserWaterBottle) {
                    return prevBottle != null ? prevBottle.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                BlockPos blockpos = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
                IBlockState state = world.getBlockState(blockpos);
                Block block = state.getBlock();
                Material material = state.getMaterial();
                if (!Material.WATER.equals(material) || !(block instanceof BlockLiquid) || state.getValue(BlockLiquid.LEVEL) != 0) {
                    return prevBottle != null ? prevBottle.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                ItemStack out = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.WATER);
                stack.shrink(1);
                world.playEvent(1000, source.getBlockPos(), 0);
                if (stack.isEmpty()) {
                    return out;
                }
                if (((TileEntityDispenser) source.getBlockTileEntity()).addItemStack(out) < 0) {
                    defaultDispense.dispense(source, out);
                }
                return stack;
            }
        });

        registerMinecartFiller(Item.getItemFromBlock(Blocks.CHEST), EntityMinecart.Type.CHEST, defaultDispense);
        registerMinecartFiller(Item.getItemFromBlock(Blocks.HOPPER), EntityMinecart.Type.HOPPER, defaultDispense);
        registerMinecartFiller(Item.getItemFromBlock(Blocks.FURNACE), EntityMinecart.Type.FURNACE, defaultDispense);
        registerMinecartFiller(Item.getItemFromBlock(Blocks.TNT), EntityMinecart.Type.TNT, defaultDispense);
    }

    private static void registerMinecartFiller(Item item, final EntityMinecart.Type type, final BehaviorDefaultDispenseItem defaultDispense) {
        final IBehaviorDispenseItem prev = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(item);
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(item, new IBehaviorDispenseItem() {
            @Override
            public ItemStack dispense(IBlockSource source, ItemStack stack) {
                World world = source.getWorld();
                if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.dispenserMinecartFiller) {
                    return prev != null ? prev.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                BlockPos blockpos = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
                List<EntityMinecartEmpty> list = world.getEntitiesWithinAABB(EntityMinecartEmpty.class, new AxisAlignedBB(blockpos));
                if (list.isEmpty()) {
                    return prev != null ? prev.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                EntityMinecartEmpty minecart = list.get(0);
                minecart.setDead();
                EntityMinecart filled = EntityMinecart.create(minecart.world, minecart.posX, minecart.posY, minecart.posZ, type);
                filled.motionX = minecart.motionX;
                filled.motionY = minecart.motionY;
                filled.motionZ = minecart.motionZ;
                filled.rotationPitch = minecart.rotationPitch;
                filled.rotationYaw = minecart.rotationYaw;
                minecart.world.spawnEntity(filled);
                stack.shrink(1);
                world.playEvent(1000, source.getBlockPos(), 0);
                return stack;
            }
        });
    }
}
