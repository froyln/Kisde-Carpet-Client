package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.resource.Identifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class LifeTimeTrackerHelper {
    public static final class EntityStats {
        public long spawned;
        public long removed;
        public long totalLifeTicks;
        public long minLifeTicks = Long.MAX_VALUE;
        public long maxLifeTicks = 0L;
    }

    private static volatile boolean tracking = false;
    private static volatile long startTick = 0L;
    private static final Map<Integer, Long> SPAWN_TICKS = new HashMap<>();
    private static final Map<String, EntityStats> STATS = new LinkedHashMap<>();

    private LifeTimeTrackerHelper() {
    }

    public static boolean isTracking() {
        return tracking;
    }

    public static void start(long currentTick) {
        tracking = true;
        startTick = currentTick;
        SPAWN_TICKS.clear();
        STATS.clear();
    }

    public static void stop() {
        tracking = false;
    }

    public static void clear() {
        tracking = false;
        startTick = 0L;
        SPAWN_TICKS.clear();
        STATS.clear();
    }

    public static long getElapsedTicks(long currentTick) {
        return Math.max(1L, currentTick - startTick);
    }

    public static boolean isTrackable(Entity entity) {
        return entity instanceof MobEntity
                || entity instanceof ItemEntity
                || entity instanceof ExperienceOrbEntity
                || entity instanceof BoatEntity
                || entity instanceof MinecartEntity;
    }

    public static String keyFor(Entity entity) {
        Identifier key = Entities.getKey(entity);
        return key != null ? key.getPath() : entity.getClass().getSimpleName().toLowerCase();
    }

    public static void onSpawn(Entity entity, long tick) {
        if (!tracking || entity == null || !isTrackable(entity)) {
            return;
        }
        SPAWN_TICKS.put(entity.getNetworkId(), tick);
        STATS.computeIfAbsent(keyFor(entity), k -> new EntityStats()).spawned++;
    }

    public static void onRemoved(Entity entity, long tick) {
        if (!tracking || entity == null || !isTrackable(entity)) {
            return;
        }
        Long born = SPAWN_TICKS.remove(entity.getNetworkId());
        if (born == null) {
            return;
        }
        long life = Math.max(0L, tick - born);
        EntityStats s = STATS.computeIfAbsent(keyFor(entity), k -> new EntityStats());
        s.removed++;
        s.totalLifeTicks += life;
        if (life < s.minLifeTicks) s.minLifeTicks = life;
        if (life > s.maxLifeTicks) s.maxLifeTicks = life;
    }

    public static Map<String, EntityStats> getStats() {
        return Collections.unmodifiableMap(STATS);
    }
}
