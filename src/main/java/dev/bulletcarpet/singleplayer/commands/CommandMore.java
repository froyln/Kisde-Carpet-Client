package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class CommandMore extends AbstractCommand {
    @Override
    public String getName() {
        return "more";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/more";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandPermitted("commandMore", sender);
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
        if (held.isEmpty()) {
            held = player.getItemInOffHand();
        }
        if (held.isEmpty()) {
            throw new CommandException("You are not holding an item");
        }
        boolean stacking = SingleplayerCarpetSettings.stackableShulkersPlayerInventory;
        if (stacking) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
        try {
            held.setSize(held.getMaxSize());
        } finally {
            if (stacking) {
                SingleplayerMixinState.endPlayerInventoryStacking();
            }
        }
        player.playerMenu.updateListeners();
    }
}
