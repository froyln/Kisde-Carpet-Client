package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class CommandHat extends AbstractCommand {
    @Override
    public String getName() {
        return "hat";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/hat";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandPermitted("commandHat", sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!canUse(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        if (args.length != 0) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        ServerPlayerEntity player = asPlayer(sender);
        ItemStack held = player.getItemInMainHand();
        ItemStack oldHat = player.getEquipment(EquipmentSlot.HEAD);
        if (!player.abilities.creativeMode && EnchantmentHelper.getBindingCurseLevel(oldHat)) {
            throw new CommandException("Cannot remove a binding cursed item");
        }
        ItemStack hat = held.copy();
        hat.setSize(1);
        if (!player.abilities.creativeMode) {
            held.decrease(1);
        }
        player.setEquipment(EquipmentSlot.HEAD, hat);
        if (!player.abilities.creativeMode) {
            player.inventory.offerItem(player.world, oldHat);
        }
        player.playerMenu.updateListeners();
    }
}
