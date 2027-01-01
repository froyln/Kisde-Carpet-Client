package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.mixin.singleplayer.EntityAITasksAccessor;
import dev.bulletcarpet.mixin.singleplayer.EntityRidingAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.living.mob.monster.HuskEntity;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.Set;

public final class SingleplayerMixinState {
    public static final Logger LOGGER = LogManager.getLogger("Kisde-Carpet");
    private static final Properties AI_NAMES = new Properties();

    static {
        try (InputStream in = SingleplayerMixinState.class.getResourceAsStream("/assets/bulletcarpet/mob_ai_names.properties")) {
            AI_NAMES.load(in);
        } catch (IOException | NullPointerException e) {
            LOGGER.warn("Cannot read the names of the mob AI tasks", e);
        }
    }

    public static final Random GOLEM_RNG = new Random();

    public static final Set<BlockPos> PISTON_DUPE_FIX_LOCATIONS = new HashSet<>();

    public static final ThreadLocal<Integer> PLAYER_INVENTORY_STACKING_DEPTH = new ThreadLocal<Integer>() {
        @Override
        protected Integer initialValue() {
            return 0;
        }
    };

    public static void beginPlayerInventoryStacking() {
        PLAYER_INVENTORY_STACKING_DEPTH.set(PLAYER_INVENTORY_STACKING_DEPTH.get() + 1);
    }

    public static void endPlayerInventoryStacking() {
        int depth = PLAYER_INVENTORY_STACKING_DEPTH.get() - 1;
        PLAYER_INVENTORY_STACKING_DEPTH.set(Math.max(0, depth));
    }

    public static boolean isPlayerInventoryStacking() {
        if (PLAYER_INVENTORY_STACKING_DEPTH.get() > 0) {
            return true;
        }
        if (dev.bulletcarpet.singleplayer.SingleplayerCarpetServer.isActiveForClient()) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            return mc != null && mc.isOnSameThread();
        }
        return false;
    }

    public static int limitITTCounter = 0;

    public static final double[] TNT_MOVE_CACHE = new double[12];
    public static final boolean[] TNT_MOVE_BOOL_CACHE = new boolean[2];
    public static int tntMoveCacheTime = -1;
    public static int tntMoveCacheDim = Integer.MIN_VALUE;

    public static final double[] FALLING_MOVE_CACHE = new double[12];
    public static final boolean[] FALLING_MOVE_BOOL_CACHE = new boolean[2];
    public static int fallingMoveCacheTime = -1;
    public static int fallingMoveCacheDim = Integer.MIN_VALUE;

    public static final java.util.Random END_RNG_RANDOM = new java.util.Random();

    public static java.util.Random setEndRngSeed(int chunkX, int chunkZ, int seed) {
        long i = (long) chunkX * 341873128712L + (long) chunkZ * 132897987541L + (long) seed;
        END_RNG_RANDOM.setSeed(i);
        return END_RNG_RANDOM;
    }

    public static boolean hasPlayerPassenger(Entity entity) {
        if (entity == null) {
            return false;
        }
        for (Entity passenger : entity.getPassengers()) {
            if (passenger instanceof net.minecraft.entity.living.player.PlayerEntity || hasPlayerPassenger(passenger)) {
                return true;
            }
        }
        return false;
    }

    public static void dismountRidingEntityBase(Entity entity) {
        EntityRidingAccessor accessor = (EntityRidingAccessor) entity;
        Entity mount = accessor.kisde$getRidingEntity();
        if (mount != null) {
            accessor.kisde$setRidingEntity(null);
            ((EntityRidingAccessor) mount).kisde$removePassenger(entity);
        }
    }

    public static void submitAsyncBeaconUpdate(final net.minecraft.world.World world, final BlockPos pos, final net.minecraft.block.Block block) {
        net.minecraft.util.HttpUtil.DOWNLOAD_THREAD_FACTORY.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    world.onBlockChanged(pos, block, true);
                } catch (Throwable e) {
                    LOGGER.debug("asyncBeaconUpdates error at {}", pos, e);
                }
            }
        });
    }

    public static final ThreadLocal<Boolean> IGNORE_CHEST_OBSTRUCTION = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return Boolean.FALSE;
        }
    };

    public static final Set<String> BLOCKED_CHEAT_COMMANDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("gamemode", "tp", "teleport", "give", "setblock", "summon"))
    );

    public static final List<Biome.SpawnEntry> SHULKER_SPAWN =
            Collections.singletonList(new Biome.SpawnEntry(ShulkerEntity.class, 10, 4, 4));

    public static final List<Biome.SpawnEntry> HUSK_SPAWN =
            Collections.singletonList(new Biome.SpawnEntry(HuskEntity.class, 10, 4, 4));

    private static volatile Field aiTaskActionField;

    private SingleplayerMixinState() {
    }

    public static String describeExecutingTasks(GoalSelector tasks) {
        if (tasks == null) {
            return "";
        }
        Set<?> executing = ((EntityAITasksAccessor) tasks).kisde$getExecutingTaskEntries();
        if (executing == null || executing.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Object entry : executing) {
            if (entry == null) {
                continue;
            }
            Object action = extractAiAction(entry);
            if (action != null) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                Class<?> type = action.getClass();
                String name = (type.isAnonymousClass() ? type.getSuperclass() : type).getSimpleName();
                sb.append(AI_NAMES.getProperty(name, name));
            }
        }
        return sb.toString();
    }

    private static Object extractAiAction(Object entry) {
        Field f = aiTaskActionField;
        if (f == null) {
            for (Field candidate : entry.getClass().getDeclaredFields()) {
                if (Goal.class.isAssignableFrom(candidate.getType())) {
                    candidate.setAccessible(true);
                    aiTaskActionField = candidate;
                    f = candidate;
                    break;
                }
            }
        }
        if (f == null) {
            return null;
        }
        try {
            return f.get(entry);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    public static void teleportPlayerAcrossDimensions(MinecraftServer server, ServerPlayerEntity player, ServerPlayerEntity target) {
        teleportPlayerToPosition(server, player, target.dimension, target.x, target.y, target.z,
                target.yaw, target.pitch);
    }

    public static void teleportPlayerToPosition(MinecraftServer server, ServerPlayerEntity player,
                                                int dimension, double x, double y, double z,
                                                float yaw, float pitch) {
        if (player.dimension == dimension) {
            player.networkHandler.teleport(x, y, z, yaw, pitch);
            return;
        }
        ServerWorld worldFrom = (ServerWorld) player.world;
        ServerWorld worldTo = server.getWorld(dimension);
        if (worldTo == null) {
            player.networkHandler.teleport(x, y, z, yaw, pitch);
            return;
        }
        player.dimension = dimension;

        player.networkHandler.sendPacket(new PlayerRespawnS2CPacket(
                dimension,
                worldFrom.getDifficulty(),
                worldFrom.getData().getGeneratorType(),
                player.interactionManager.getGameMode()
        ));
        server.getPlayerManager().updatePermissions(player);
        worldFrom.removeEntityNow(player);
        player.removed = false;
        player.setPositionAndAngles(x, y, z, yaw, pitch);

        worldFrom.tickEntity(player, false);
        worldTo.addEntity(player);
        worldTo.tickEntity(player, false);

        player.setWorld(worldTo);
        server.getPlayerManager().onChangedDimension(player, worldFrom);

        player.teleport(x, y, z);
        player.interactionManager.setWorld(worldTo);
        server.getPlayerManager().sendWorldInfo(player, worldTo);
        server.getPlayerManager().sendPlayerInfo(player);
    }
}
