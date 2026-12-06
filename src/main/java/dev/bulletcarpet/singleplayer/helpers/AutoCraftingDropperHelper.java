package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class AutoCraftingDropperHelper {
    private AutoCraftingDropperHelper() {
    }

    public static boolean tryAutoCraft(World worldIn, BlockPos pos) {
        BlockPos front = pos.offset(worldIn.getBlockState(pos).getValue(BlockDispenser.FACING));
        if (worldIn.getBlockState(front).getBlock() != Blocks.CRAFTING_TABLE) {
            return false;
        }
        TileEntity te = worldIn.getTileEntity(pos);
        if (!(te instanceof TileEntityDispenser)) {
            return false;
        }
        TileEntityDispenser dispenserTE = (TileEntityDispenser) te;
        InventoryCrafting craftingInventory = new InventoryCrafting(new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer playerIn) {
                return false;
            }
        }, 3, 3);
        for (int i = 0; i < 9; i++) {
            craftingInventory.setInventorySlotContents(i, dispenserTE.getStackInSlot(i));
        }
        IRecipe recipe = CraftingManager.findMatchingRecipe(craftingInventory, worldIn);
        if (recipe == null) {
            return false;
        }
        Vec3d target = new Vec3d(front).add(0.5D, 0.2D, 0.5D);
        ItemStack result = recipe.getCraftingResult(craftingInventory);
        spawnItemStack(worldIn, target.x, target.y, target.z, result);

        NonNullList<ItemStack> remaining = recipe.getRemainingItems(craftingInventory);
        for (int i = 0; i < remaining.size(); ++i) {
            ItemStack slotStack = dispenserTE.getStackInSlot(i);
            ItemStack remStack = remaining.get(i);
            if (!slotStack.isEmpty()) {
                dispenserTE.decrStackSize(i, 1);
                slotStack = dispenserTE.getStackInSlot(i);
            }
            if (!remStack.isEmpty()) {
                if (slotStack.isEmpty()) {
                    dispenserTE.setInventorySlotContents(i, remStack);
                } else if (ItemStack.areItemsEqual(slotStack, remStack) && ItemStack.areItemStackTagsEqual(slotStack, remStack)) {
                    remStack.grow(slotStack.getCount());
                    dispenserTE.setInventorySlotContents(i, remStack);
                } else {
                    spawnItemStack(worldIn, target.x, target.y, target.z, remStack);
                }
            }
        }
        return true;
    }

    public static int getComparatorOutput(World worldIn, BlockPos pos) {
        BlockPos front = pos.offset(worldIn.getBlockState(pos).getValue(BlockDispenser.FACING));
        if (worldIn.getBlockState(front).getBlock() != Blocks.CRAFTING_TABLE) {
            return -1;
        }
        TileEntity te = worldIn.getTileEntity(pos);
        if (!(te instanceof TileEntityDispenser)) {
            return -1;
        }
        TileEntityDispenser dispenserTE = (TileEntityDispenser) te;
        int filled = 0;
        for (int i = 0; i < 9; i++) {
            if (!dispenserTE.getStackInSlot(i).isEmpty()) {
                filled++;
            }
        }
        return (filled * 15) / 9;
    }

    private static void spawnItemStack(World worldIn, double x, double y, double z, ItemStack stack) {
        while (!stack.isEmpty()) {
            EntityItem entityitem = new EntityItem(worldIn, x, y, z, stack.splitStack(worldIn.rand.nextInt(21) + 10));
            entityitem.motionX = worldIn.rand.nextGaussian() * 0.05D;
            entityitem.motionY = worldIn.rand.nextGaussian() * 0.05D + 0.2D;
            entityitem.motionZ = worldIn.rand.nextGaussian() * 0.05D;
            worldIn.spawnEntity(entityitem);
        }
    }
}
