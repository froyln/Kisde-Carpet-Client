package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandInventory extends AbstractCommand {
    private static final class PlayerInventoryView implements Inventory {
        private final ServerPlayerEntity target;

        PlayerInventoryView(ServerPlayerEntity target) {
            this.target = target;
        }

        @Override
        public int getSize() {
            return 45;
        }

        @Override
        public boolean isEmpty() {
            return target.inventory.isEmpty();
        }

        @Override
        public ItemStack getItem(int index) {
            if (index < 0 || index >= target.inventory.getSize()) {
                return ItemStack.EMPTY;
            }
            return target.inventory.getItem(index);
        }

        @Override
        public ItemStack removeItem(int index, int count) {
            if (index < 0 || index >= target.inventory.getSize()) {
                return ItemStack.EMPTY;
            }
            return target.inventory.removeItem(index, count);
        }

        @Override
        public ItemStack removeItemQuietly(int index) {
            if (index < 0 || index >= target.inventory.getSize()) {
                return ItemStack.EMPTY;
            }
            return target.inventory.removeItemQuietly(index);
        }

        @Override
        public void setItem(int index, ItemStack stack) {
            if (index >= 0 && index < target.inventory.getSize()) {
                target.inventory.setItem(index, stack);
            }
        }

        @Override
        public int getMaxStackSize() {
            return target.inventory.getMaxStackSize();
        }

        @Override
        public void markDirty() {
            target.inventory.markDirty();
            target.playerMenu.updateListeners();
        }

        @Override
        public boolean isValid(PlayerEntity player) {
            return !target.removed && !target.isDisconnected();
        }

        @Override
        public void onOpen(PlayerEntity player) {
        }

        @Override
        public void onClose(PlayerEntity player) {
        }

        @Override
        public boolean isItemAllowed(int index, ItemStack stack) {
            return index >= 0 && index < target.inventory.getSize();
        }

        @Override
        public int getData(int id) {
            return 0;
        }

        @Override
        public void setData(int id, int value) {
        }

        @Override
        public int getDataSize() {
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
        public Text getDisplayName() {
            return new LiteralText(getName());
        }
    }

    @Override
    public String getName() {
        return "view";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/view <inv|echest> <player>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandInventory && super.canUse(server, sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandInventory) {
            throw new CommandException("/view is disabled (/carpet commandInventory true)");
        }
        if (args.length != 2) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        ServerPlayerEntity viewer = asPlayer(sender);
        ServerPlayerEntity target = parsePlayer(server, sender, args[1]);
        if ("echest".equalsIgnoreCase(args[0])) {
            viewer.openChestMenu(target.getEnderChestInventory());
            return;
        }
        if ("inv".equalsIgnoreCase(args[0])) {
            viewer.openChestMenu(new PlayerInventoryView(target));
            return;
        }
        throw new IncorrectUsageException(getUsage(sender));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandInventory) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, "inv", "echest");
        }
        if (args.length == 2) {
            return suggestMatching(args, server.getPlayerNames());
        }
        return Collections.emptyList();
    }
}
