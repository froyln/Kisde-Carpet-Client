package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerSitHelper {
    public static final String SEAT_TAG = "kisde_carpet_seat";
    private static final Map<UUID, Sneaks> SNEAKS = new HashMap<>();
    private static final Map<ServerPlayerEntity, ArmorStandEntity> SEATS = new HashMap<>();
    private static final Set<UUID> HELD_SNEAK = new HashSet<>();

    private PlayerSitHelper() {
    }

    public static boolean isSeat(Entity entity) {
        return entity != null && (SEATS.containsValue(entity) || entity.getCommandTags().contains(SEAT_TAG));
    }

    public static boolean inputSneaking(ServerPlayerEntity player, boolean value) {
        if (!HELD_SNEAK.contains(player.getUuid())) {
            return value;
        }
        if (!value) {
            HELD_SNEAK.remove(player.getUuid());
        }
        return false;
    }

    public static final class Sneaks {
        private long last;
        private int count;

        public boolean start(long now, boolean onGround) {
            if (!onGround) {
                count = 0;
                return false;
            }
            count = count > 0 && now - last < 300L && now >= last ? count + 1 : 1;
            last = now;
            if (count < 3) {
                return false;
            }
            count = 0;
            return true;
        }
    }

    public static void setSneaking(ServerPlayerEntity player, boolean value) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(player.world)) {
            player.setSneaking(value);
            return;
        }
        if (HELD_SNEAK.contains(player.getUuid())) {
            player.setSneaking(inputSneaking(player, value));
            return;
        }
        if (!SingleplayerCarpetSettings.playerSit || !value || player.isSneaking()) {
            player.setSneaking(value);
            return;
        }
        player.setSneaking(true);
        if (player.isRiding() || !SNEAKS.computeIfAbsent(player.getUuid(), id -> new Sneaks())
                .start(System.nanoTime() / 1_000_000L, player.onGround)) {
            return;
        }
        ArmorStandEntity seat = new ArmorStandEntity(player.world, player.x, player.y, player.z);
        NbtCompound nbt = seat.writeNbtWithoutId(new NbtCompound());
        nbt.putBoolean("Marker", true);
        nbt.putBoolean("Invisible", true);
        nbt.putBoolean("NoGravity", true);
        nbt.putBoolean("Invulnerable", true);
        seat.readNbt(nbt);
        seat.addCommandTag(SEAT_TAG);
        seat.yaw = player.yaw;
        if (!player.world.addEntity(seat)) {
            return;
        }
        player.setSneaking(false);
        if (!player.startRiding(seat, true)) {
            seat.remove();
            return;
        }
        SEATS.put(player, seat);
        HELD_SNEAK.add(player.getUuid());
        player.networkHandler.sendPacket(new EntityDataS2CPacket(player.getNetworkId(), player.getSyncedData(), true));
        player.getServerWorld().getEntityMap().sendPacketToAll(seat, new EntityPassengersS2CPacket(seat));
    }

    public static void remove(ServerPlayerEntity player) {
        SNEAKS.remove(player.getUuid());
        HELD_SNEAK.remove(player.getUuid());
        ArmorStandEntity seat = SEATS.remove(player);
        if (seat != null) {
            if (player.getMount() == seat) {
                player.stopRiding();
            }
            seat.remove();
        }
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<ServerPlayerEntity, ArmorStandEntity>> it = SEATS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<ServerPlayerEntity, ArmorStandEntity> entry = it.next();
            ServerPlayerEntity player = entry.getKey();
            ArmorStandEntity seat = entry.getValue();
            if (!SingleplayerCarpetSettings.playerSit || seat.removed || !player.isAlive()
                    || player.world != seat.world || player.getMount() != seat
                    || server.getPlayerManager().get(player.getUuid()) != player) {
                if (player.getMount() == seat) {
                    player.stopRiding();
                }
                seat.remove();
                HELD_SNEAK.remove(player.getUuid());
                it.remove();
            }
        }
        if (!SingleplayerCarpetSettings.playerSit) {
            SNEAKS.clear();
        } else {
            SNEAKS.keySet().removeIf(id -> server.getPlayerManager().get(id) == null);
        }
    }

    public static void clear() {
        for (Map.Entry<ServerPlayerEntity, ArmorStandEntity> entry : SEATS.entrySet()) {
            ServerPlayerEntity player = entry.getKey();
            ArmorStandEntity seat = entry.getValue();
            if (player.getMount() == seat) {
                player.stopRiding();
            }
            seat.remove();
        }
        SEATS.clear();
        SNEAKS.clear();
        HELD_SNEAK.clear();
    }
}
