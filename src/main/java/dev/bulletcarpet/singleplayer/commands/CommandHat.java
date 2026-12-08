package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;

public class CommandHat extends CommandBase {
    @Override
    public String getName() {
        return "hat";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/hat";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandPermitted("commandHat", sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!checkPermission(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        if (args.length != 0) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        ItemStack held = player.getHeldItemMainhand();
        ItemStack oldHat = player.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        if (!player.capabilities.isCreativeMode && EnchantmentHelper.hasBindingCurse(oldHat)) {
            throw new CommandException("Cannot remove a binding cursed item");
        }
        ItemStack hat = held.copy();
        hat.setCount(1);
        if (!player.capabilities.isCreativeMode) {
            held.shrink(1);
        }
        player.setItemStackToSlot(EntityEquipmentSlot.HEAD, hat);
        if (!player.capabilities.isCreativeMode) {
            player.inventory.placeItemBackInInventory(player.world, oldHat);
        }
        player.inventoryContainer.detectAndSendChanges();
    }
}
