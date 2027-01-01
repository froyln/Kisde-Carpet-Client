package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class AutoCraftingDropperHelper {
    private AutoCraftingDropperHelper() {
    }

    public static boolean tryAutoCraft(World worldIn, BlockPos pos) {
        BlockPos front = pos.offset(worldIn.getBlockState(pos).get(DispenserBlock.FACING));
        if (worldIn.getBlockState(front).getBlock() != Blocks.CRAFTING_TABLE) {
            return false;
        }
        BlockEntity te = worldIn.getBlockEntity(pos);
        if (!(te instanceof DispenserBlockEntity)) {
            return false;
        }
        DispenserBlockEntity dispenserTE = (DispenserBlockEntity) te;
        CraftingInventory craftingInventory = new CraftingInventory(new InventoryMenu() {
            @Override
            public boolean isValid(PlayerEntity playerIn) {
                return false;
            }
        }, 3, 3);
        for (int i = 0; i < 9; i++) {
            craftingInventory.setItem(i, dispenserTE.getItem(i));
        }
        Recipe recipe = CraftingManager.findRecipe(craftingInventory, worldIn);
        if (recipe == null) {
            return false;
        }
        Vec3d target = new Vec3d(front).add(0.5D, 0.2D, 0.5D);
        ItemStack result = recipe.getResult(craftingInventory);
        spawnItemStack(worldIn, target.x, target.y, target.z, result);

        DefaultedList<ItemStack> remaining = recipe.getRemainder(craftingInventory);
        for (int i = 0; i < remaining.size(); ++i) {
            ItemStack slotStack = dispenserTE.getItem(i);
            ItemStack remStack = remaining.get(i);
            if (!slotStack.isEmpty()) {
                dispenserTE.removeItem(i, 1);
                slotStack = dispenserTE.getItem(i);
            }
            if (!remStack.isEmpty()) {
                if (slotStack.isEmpty()) {
                    dispenserTE.setItem(i, remStack);
                } else if (ItemStack.matchesItem(slotStack, remStack) && ItemStack.matchesNbt(slotStack, remStack)) {
                    remStack.increase(slotStack.getSize());
                    dispenserTE.setItem(i, remStack);
                } else {
                    spawnItemStack(worldIn, target.x, target.y, target.z, remStack);
                }
            }
        }
        return true;
    }

    public static int getComparatorOutput(World worldIn, BlockPos pos) {
        BlockPos front = pos.offset(worldIn.getBlockState(pos).get(DispenserBlock.FACING));
        if (worldIn.getBlockState(front).getBlock() != Blocks.CRAFTING_TABLE) {
            return -1;
        }
        BlockEntity te = worldIn.getBlockEntity(pos);
        if (!(te instanceof DispenserBlockEntity)) {
            return -1;
        }
        DispenserBlockEntity dispenserTE = (DispenserBlockEntity) te;
        int filled = 0;
        for (int i = 0; i < 9; i++) {
            if (!dispenserTE.getItem(i).isEmpty()) {
                filled++;
            }
        }
        return (filled * 15) / 9;
    }

    private static void spawnItemStack(World worldIn, double x, double y, double z, ItemStack stack) {
        while (!stack.isEmpty()) {
            ItemEntity entityitem = new ItemEntity(worldIn, x, y, z, stack.split(worldIn.random.nextInt(21) + 10));
            entityitem.velocityX = worldIn.random.nextGaussian() * 0.05D;
            entityitem.velocityY = worldIn.random.nextGaussian() * 0.05D + 0.2D;
            entityitem.velocityZ = worldIn.random.nextGaussian() * 0.05D;
            worldIn.addEntity(entityitem);
        }
    }
}
