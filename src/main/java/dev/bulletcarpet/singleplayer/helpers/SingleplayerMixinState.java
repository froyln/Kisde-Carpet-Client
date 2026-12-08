package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.mixin.singleplayer.EntityAITasksAccessor;
import dev.bulletcarpet.mixin.singleplayer.EntityRidingAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityShulker;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketRespawn;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class SingleplayerMixinState {
    public static final Logger LOGGER = LogManager.getLogger("Kisde-Carpet");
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
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
            return mc != null && mc.isCallingFromMinecraftThread();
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
            if (passenger instanceof net.minecraft.entity.player.EntityPlayer || hasPlayerPassenger(passenger)) {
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
        net.minecraft.util.HttpUtil.DOWNLOADER_EXECUTOR.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    world.notifyNeighborsRespectDebug(pos, block, true);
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

    public static final List<Biome.SpawnListEntry> SHULKER_SPAWN =
            Collections.singletonList(new Biome.SpawnListEntry(EntityShulker.class, 10, 4, 4));

    public static final List<Biome.SpawnListEntry> HUSK_SPAWN =
            Collections.singletonList(new Biome.SpawnListEntry(EntityHusk.class, 10, 4, 4));

    private static volatile Field aiTaskActionField;

    private SingleplayerMixinState() {
    }

    public static String describeExecutingTasks(EntityAITasks tasks) {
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
                sb.append(action.getClass().getSimpleName());
            }
        }
        return sb.toString();
    }

    private static Object extractAiAction(Object entry) {
        Field f = aiTaskActionField;
        if (f == null) {
            for (Field candidate : entry.getClass().getDeclaredFields()) {
                if (EntityAIBase.class.isAssignableFrom(candidate.getType())) {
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

    public static void teleportPlayerAcrossDimensions(MinecraftServer server, EntityPlayerMP player, EntityPlayerMP target) {
        teleportPlayerToPosition(server, player, target.dimension, target.posX, target.posY, target.posZ,
                target.rotationYaw, target.rotationPitch);
    }

    public static void teleportPlayerToPosition(MinecraftServer server, EntityPlayerMP player,
                                                int dimension, double x, double y, double z,
                                                float yaw, float pitch) {
        if (player.dimension == dimension) {
            player.connection.setPlayerLocation(x, y, z, yaw, pitch);
            return;
        }
        WorldServer worldFrom = (WorldServer) player.world;
        WorldServer worldTo = server.getWorld(dimension);
        if (worldTo == null) {
            player.connection.setPlayerLocation(x, y, z, yaw, pitch);
            return;
        }
        player.dimension = dimension;

        player.connection.sendPacket(new SPacketRespawn(
                dimension,
                worldFrom.getDifficulty(),
                worldFrom.getWorldInfo().getTerrainType(),
                player.interactionManager.getGameType()
        ));
        server.getPlayerList().updatePermissionLevel(player);
        worldFrom.removeEntityDangerously(player);
        player.isDead = false;
        player.setLocationAndAngles(x, y, z, yaw, pitch);

        worldFrom.updateEntityWithOptionalForce(player, false);
        worldTo.spawnEntity(player);
        worldTo.updateEntityWithOptionalForce(player, false);

        player.setWorld(worldTo);
        server.getPlayerList().preparePlayer(player, worldFrom);

        player.setPositionAndUpdate(x, y, z);
        player.interactionManager.setWorld(worldTo);
        server.getPlayerList().updateTimeAndWeatherForPlayer(player, worldTo);
        server.getPlayerList().syncPlayerInventory(player);
    }
}
