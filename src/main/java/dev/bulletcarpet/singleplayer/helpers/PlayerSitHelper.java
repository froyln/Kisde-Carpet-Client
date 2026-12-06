package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.SPacketEntityMetadata;
import net.minecraft.network.play.server.SPacketSetPassengers;
import net.minecraft.server.MinecraftServer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerSitHelper {
    public static final String SEAT_TAG = "kisde_carpet_seat";
    private static final Map<UUID, Sneaks> SNEAKS = new HashMap<>();
    private static final Map<EntityPlayerMP, EntityArmorStand> SEATS = new HashMap<>();
    private static final Set<UUID> HELD_SNEAK = new HashSet<>();

    private PlayerSitHelper() {
    }

    public static boolean isSeat(Entity entity) {
        return entity != null && (SEATS.containsValue(entity) || entity.getTags().contains(SEAT_TAG));
    }

    public static boolean inputSneaking(EntityPlayerMP player, boolean value) {
        if (!HELD_SNEAK.contains(player.getUniqueID())) {
            return value;
        }
        if (!value) {
            HELD_SNEAK.remove(player.getUniqueID());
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

    public static void setSneaking(EntityPlayerMP player, boolean value) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(player.world)) {
            player.setSneaking(value);
            return;
        }
        if (HELD_SNEAK.contains(player.getUniqueID())) {
            player.setSneaking(inputSneaking(player, value));
            return;
        }
        if (!SingleplayerCarpetSettings.playerSit || !value || player.isSneaking()) {
            player.setSneaking(value);
            return;
        }
        player.setSneaking(true);
        if (player.isRiding() || !SNEAKS.computeIfAbsent(player.getUniqueID(), id -> new Sneaks())
                .start(System.nanoTime() / 1_000_000L, player.onGround)) {
            return;
        }
        EntityArmorStand seat = new EntityArmorStand(player.world, player.posX, player.posY, player.posZ);
        NBTTagCompound nbt = seat.writeToNBT(new NBTTagCompound());
        nbt.setBoolean("Marker", true);
        nbt.setBoolean("Invisible", true);
        nbt.setBoolean("NoGravity", true);
        nbt.setBoolean("Invulnerable", true);
        seat.readFromNBT(nbt);
        seat.addTag(SEAT_TAG);
        seat.rotationYaw = player.rotationYaw;
        if (!player.world.spawnEntity(seat)) {
            return;
        }
        player.setSneaking(false);
        if (!player.startRiding(seat, true)) {
            seat.setDead();
            return;
        }
        SEATS.put(player, seat);
        HELD_SNEAK.add(player.getUniqueID());
        player.connection.sendPacket(new SPacketEntityMetadata(player.getEntityId(), player.getDataManager(), true));
        player.getServerWorld().getEntityTracker().sendToTrackingAndSelf(seat, new SPacketSetPassengers(seat));
    }

    public static void remove(EntityPlayerMP player) {
        SNEAKS.remove(player.getUniqueID());
        HELD_SNEAK.remove(player.getUniqueID());
        EntityArmorStand seat = SEATS.remove(player);
        if (seat != null) {
            if (player.getRidingEntity() == seat) {
                player.dismountRidingEntity();
            }
            seat.setDead();
        }
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<EntityPlayerMP, EntityArmorStand>> it = SEATS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<EntityPlayerMP, EntityArmorStand> entry = it.next();
            EntityPlayerMP player = entry.getKey();
            EntityArmorStand seat = entry.getValue();
            if (!SingleplayerCarpetSettings.playerSit || seat.isDead || !player.isEntityAlive()
                    || player.world != seat.world || player.getRidingEntity() != seat
                    || server.getPlayerList().getPlayerByUUID(player.getUniqueID()) != player) {
                if (player.getRidingEntity() == seat) {
                    player.dismountRidingEntity();
                }
                seat.setDead();
                HELD_SNEAK.remove(player.getUniqueID());
                it.remove();
            }
        }
        if (!SingleplayerCarpetSettings.playerSit) {
            SNEAKS.clear();
        } else {
            SNEAKS.keySet().removeIf(id -> server.getPlayerList().getPlayerByUUID(id) == null);
        }
    }

    public static void clear() {
        for (Map.Entry<EntityPlayerMP, EntityArmorStand> entry : SEATS.entrySet()) {
            EntityPlayerMP player = entry.getKey();
            EntityArmorStand seat = entry.getValue();
            if (player.getRidingEntity() == seat) {
                player.dismountRidingEntity();
            }
            seat.setDead();
        }
        SEATS.clear();
        SNEAKS.clear();
        HELD_SNEAK.clear();
    }
}
