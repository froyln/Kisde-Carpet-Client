package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;

public class CommandMore extends CommandBase {
    @Override
    public String getName() {
        return "more";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/more";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandPermitted("commandMore", sender);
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
        if (held.isEmpty()) {
            held = player.getHeldItemOffhand();
        }
        if (held.isEmpty()) {
            throw new CommandException("You are not holding an item");
        }
        boolean stacking = SingleplayerCarpetSettings.stackableShulkersPlayerInventory;
        if (stacking) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
        try {
            held.setCount(held.getMaxStackSize());
        } finally {
            if (stacking) {
                SingleplayerMixinState.endPlayerInventoryStacking();
            }
        }
        player.inventoryContainer.detectAndSendChanges();
    }
}
