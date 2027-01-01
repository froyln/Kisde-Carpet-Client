package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class CarefulDropHelper {
    private static final Set<UUID> SUBSCRIBERS = new HashSet<>();
    private static final Set<UUID> BREAK_SUBSCRIBERS = new HashSet<>();
    private static final ThreadLocal<Entity> DROPPER = new ThreadLocal<>();
    private static final ThreadLocal<Entity> BREAKER = new ThreadLocal<>();

    private CarefulDropHelper() {
    }

    public static boolean toggleSubscription(UUID playerId) {
        if (SUBSCRIBERS.contains(playerId)) {
            SUBSCRIBERS.remove(playerId);
            return false;
        }
        SUBSCRIBERS.add(playerId);
        return true;
    }

    public static boolean isSubscribed(UUID playerId) {
        return SUBSCRIBERS.contains(playerId);
    }

    public static boolean toggleBreakSubscription(UUID playerId) {
        if (BREAK_SUBSCRIBERS.contains(playerId)) {
            BREAK_SUBSCRIBERS.remove(playerId);
            return false;
        }
        BREAK_SUBSCRIBERS.add(playerId);
        return true;
    }

    public static boolean isBreakSubscribed(UUID playerId) {
        return BREAK_SUBSCRIBERS.contains(playerId);
    }

    public static Entity beginBreak(Entity breaker) {
        Entity previous = BREAKER.get();
        BREAKER.set(breaker);
        return previous;
    }

    public static void endBreak(Entity previous) {
        if (previous == null) {
            BREAKER.remove();
        } else {
            BREAKER.set(previous);
        }
    }

    public static boolean isBreaking() {
        return BREAKER.get() != null;
    }

    public static boolean collectBlockDrop(World world, ItemStack stack) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.carefulBreak) {
            return false;
        }
        Entity breaker = BREAKER.get();
        if (!(breaker instanceof ServerPlayerEntity)) {
            return false;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) breaker;
        if (player.world != world || !player.isSneaking() || !BREAK_SUBSCRIBERS.contains(player.getUuid())) {
            return false;
        }
        insertIntoInventory(player, stack);
        return stack.isEmpty();
    }

    public static Entity begin(Entity attacker) {
        Entity previous = DROPPER.get();
        DROPPER.set(attacker);
        return previous;
    }

    public static void end(Entity previous) {
        if (previous == null) {
            DROPPER.remove();
        } else {
            DROPPER.set(previous);
        }
    }

    public static void collect(World world, ItemStack stack) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || !SingleplayerCarpetSettings.carefulDrop) {
            return;
        }
        Entity dropper = DROPPER.get();
        if (!(dropper instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) dropper;
        if (player.world != world || !player.isSneaking() || !SUBSCRIBERS.contains(player.getUuid())) {
            return;
        }
        insertIntoInventory(player, stack);
    }

    private static void insertIntoInventory(ServerPlayerEntity player, ItemStack stack) {
        PlayerInventory inventory = player.inventory;
        SingleplayerMixinState.beginPlayerInventoryStacking();
        try {
            while (!stack.isEmpty()) {
                int slot = stack.isDamaged() ? -1 : inventory.getSlotWithSpace(stack);
                if (slot < 0) {
                    slot = inventory.getEmptySlot();
                }
                if (slot < 0) {
                    break;
                }
                ItemStack current = inventory.getItem(slot);
                int capacity = Math.min(stack.getMaxSize(), inventory.getMaxStackSize()) - current.getSize();
                if (capacity <= 0) {
                    break;
                }
                inventory.addItem(slot, stack.split(Math.min(capacity, stack.getSize())));
            }
            inventory.markDirty();
            player.playerMenu.updateListeners();
        } finally {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }

    public static void clear() {
        SUBSCRIBERS.clear();
        BREAK_SUBSCRIBERS.clear();
        DROPPER.remove();
        BREAKER.remove();
    }
}
