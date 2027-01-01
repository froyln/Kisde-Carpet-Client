package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.Bootstrap;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.RideableMinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

import java.util.List;

public final class BetterDispenserHelper {
    private static boolean registered = false;

    private BetterDispenserHelper() {
    }

    private static Direction rotateClockwiseRelative(Direction face, Direction sourceFace) {
        face = face.clockwise(sourceFace.getAxis());
        if (sourceFace.getId() % 2 == 0) {
            face = face.clockwise(sourceFace.getAxis());
            face = face.clockwise(sourceFace.getAxis());
        }
        return face;
    }

    public static void register() {
        if (registered || !Bootstrap.isInitialized()) {
            return;
        }
        registered = true;

        final DispenseBehavior prevCactus = DispenserBlock.BEHAVIORS.get(Item.byBlock(Blocks.CACTUS));
        final DispenseItemBehavior defaultDispense = new DispenseItemBehavior();
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.CACTUS), new DispenseBehavior() {
            @Override
            public ItemStack dispense(IBlockSource source, ItemStack stack) {
                World world = source.getWorld();
                if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.rotatorBlock) {
                    return prevCactus != null ? prevCactus.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                Direction sourceFace = source.getBlockState().get(DispenserBlock.FACING);
                BlockPos blockpos = source.getPos().offset(sourceFace);
                BlockState state = world.getBlockState(blockpos);
                Block block = state.getBlock();
                if (block instanceof DispenserBlock) {
                    Direction face = rotateClockwiseRelative(state.get(DispenserBlock.FACING), sourceFace);
                    world.setBlockState(blockpos, state.set(DispenserBlock.FACING, face), 3);
                } else if (block instanceof FacingBlock) {
                    if (!(block instanceof PistonBaseBlock) || !state.get(PistonBaseBlock.EXTENDED)) {
                        if (!(block instanceof PistonHeadBlock)) {
                            Direction face = rotateClockwiseRelative(state.get(FacingBlock.FACING), sourceFace);
                            world.setBlockState(blockpos, state.set(FacingBlock.FACING, face), 3);
                        }
                    }
                } else if (block instanceof HorizontalFacingBlock
                        && !(block instanceof BedBlock)
                        && !(block instanceof DoorBlock)
                        && !(block instanceof ChestBlock)) {
                    if (sourceFace.getId() <= 1) {
                        Direction face = rotateClockwiseRelative(state.get(HorizontalFacingBlock.FACING), sourceFace);
                        world.setBlockState(blockpos, state.set(HorizontalFacingBlock.FACING, face), 3);
                    }
                }
                world.neighborChanged(blockpos, block, source.getPos());
                world.doEvent(1000, source.getPos(), 0);
                return stack;
            }
        });

        final DispenseBehavior prevBottle = DispenserBlock.BEHAVIORS.get(Items.GLASS_BOTTLE);
        DispenserBlock.BEHAVIORS.put(Items.GLASS_BOTTLE, new DispenseBehavior() {
            @Override
            public ItemStack dispense(IBlockSource source, ItemStack stack) {
                World world = source.getWorld();
                if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.dispenserWaterBottle) {
                    return prevBottle != null ? prevBottle.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                BlockPos blockpos = source.getPos().offset(source.getBlockState().get(DispenserBlock.FACING));
                BlockState state = world.getBlockState(blockpos);
                Block block = state.getBlock();
                Material material = state.getMaterial();
                if (!Material.WATER.equals(material) || !(block instanceof LiquidBlock) || state.get(LiquidBlock.LEVEL) != 0) {
                    return prevBottle != null ? prevBottle.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                ItemStack out = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                stack.decrease(1);
                world.doEvent(1000, source.getPos(), 0);
                if (stack.isEmpty()) {
                    return out;
                }
                if (((DispenserBlockEntity) source.getBlockEntity()).insertItem(out) < 0) {
                    defaultDispense.dispense(source, out);
                }
                return stack;
            }
        });

        registerMinecartFiller(Item.byBlock(Blocks.CHEST), MinecartEntity.Type.CHEST, defaultDispense);
        registerMinecartFiller(Item.byBlock(Blocks.HOPPER), MinecartEntity.Type.HOPPER, defaultDispense);
        registerMinecartFiller(Item.byBlock(Blocks.FURNACE), MinecartEntity.Type.FURNACE, defaultDispense);
        registerMinecartFiller(Item.byBlock(Blocks.TNT), MinecartEntity.Type.TNT, defaultDispense);
    }

    private static void registerMinecartFiller(Item item, final MinecartEntity.Type type, final DispenseItemBehavior defaultDispense) {
        final DispenseBehavior prev = DispenserBlock.BEHAVIORS.get(item);
        DispenserBlock.BEHAVIORS.put(item, new DispenseBehavior() {
            @Override
            public ItemStack dispense(IBlockSource source, ItemStack stack) {
                World world = source.getWorld();
                if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.dispenserMinecartFiller) {
                    return prev != null ? prev.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                BlockPos blockpos = source.getPos().offset(source.getBlockState().get(DispenserBlock.FACING));
                List<RideableMinecartEntity> list = world.getEntitiesOfType(RideableMinecartEntity.class, new Box(blockpos));
                if (list.isEmpty()) {
                    return prev != null ? prev.dispense(source, stack) : defaultDispense.dispense(source, stack);
                }
                RideableMinecartEntity minecart = list.get(0);
                minecart.remove();
                MinecartEntity filled = MinecartEntity.create(minecart.world, minecart.x, minecart.y, minecart.z, type);
                filled.velocityX = minecart.velocityX;
                filled.velocityY = minecart.velocityY;
                filled.velocityZ = minecart.velocityZ;
                filled.pitch = minecart.pitch;
                filled.yaw = minecart.yaw;
                minecart.world.addEntity(filled);
                stack.decrease(1);
                world.doEvent(1000, source.getPos(), 0);
                return stack;
            }
        });
    }
}
