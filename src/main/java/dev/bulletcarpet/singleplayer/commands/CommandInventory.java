package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandInventory extends CommandBase {
    private static final class PlayerInventoryView implements IInventory {
        private final EntityPlayerMP target;

        PlayerInventoryView(EntityPlayerMP target) {
            this.target = target;
        }

        @Override
        public int getSizeInventory() {
            return 45;
        }

        @Override
        public boolean isEmpty() {
            return target.inventory.isEmpty();
        }

        @Override
        public ItemStack getStackInSlot(int index) {
            if (index < 0 || index >= target.inventory.getSizeInventory()) {
                return ItemStack.EMPTY;
            }
            return target.inventory.getStackInSlot(index);
        }

        @Override
        public ItemStack decrStackSize(int index, int count) {
            if (index < 0 || index >= target.inventory.getSizeInventory()) {
                return ItemStack.EMPTY;
            }
            return target.inventory.decrStackSize(index, count);
        }

        @Override
        public ItemStack removeStackFromSlot(int index) {
            if (index < 0 || index >= target.inventory.getSizeInventory()) {
                return ItemStack.EMPTY;
            }
            return target.inventory.removeStackFromSlot(index);
        }

        @Override
        public void setInventorySlotContents(int index, ItemStack stack) {
            if (index >= 0 && index < target.inventory.getSizeInventory()) {
                target.inventory.setInventorySlotContents(index, stack);
            }
        }

        @Override
        public int getInventoryStackLimit() {
            return target.inventory.getInventoryStackLimit();
        }

        @Override
        public void markDirty() {
            target.inventory.markDirty();
            target.inventoryContainer.detectAndSendChanges();
        }

        @Override
        public boolean isUsableByPlayer(EntityPlayer player) {
            return !target.isDead && !target.hasDisconnected();
        }

        @Override
        public void openInventory(EntityPlayer player) {
        }

        @Override
        public void closeInventory(EntityPlayer player) {
        }

        @Override
        public boolean isItemValidForSlot(int index, ItemStack stack) {
            return index >= 0 && index < target.inventory.getSizeInventory();
        }

        @Override
        public int getField(int id) {
            return 0;
        }

        @Override
        public void setField(int id, int value) {
        }

        @Override
        public int getFieldCount() {
            return 0;
        }

        @Override
        public void clear() {
            target.inventory.clear();
        }

        @Override
        public String getName() {
            return target.getName() + "'s Inventory";
        }

        @Override
        public boolean hasCustomName() {
            return true;
        }

        @Override
        public ITextComponent getDisplayName() {
            return new TextComponentString(getName());
        }
    }

    @Override
    public String getName() {
        return "view";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/view <inv|echest> <player>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandInventory && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandInventory) {
            throw new CommandException("/view is disabled (/carpet commandInventory true)");
        }
        if (args.length != 2) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP viewer = getCommandSenderAsPlayer(sender);
        EntityPlayerMP target = getPlayer(server, sender, args[1]);
        if ("echest".equalsIgnoreCase(args[0])) {
            viewer.displayGUIChest(target.getInventoryEnderChest());
            return;
        }
        if ("inv".equalsIgnoreCase(args[0])) {
            viewer.displayGUIChest(new PlayerInventoryView(target));
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandInventory) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "inv", "echest");
        }
        if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.emptyList();
    }
}
