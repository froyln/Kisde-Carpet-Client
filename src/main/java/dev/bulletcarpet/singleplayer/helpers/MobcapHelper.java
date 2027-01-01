package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import java.util.HashSet;
import java.util.Set;

public final class MobcapHelper {
    private MobcapHelper() {
    }

    public static int countEligibleSpawningChunks(ServerWorld world) {
        Set<ChunkPos> eligible = new HashSet<>();
        int count = 0;
        for (PlayerEntity player : world.players) {
            if (player.isSpectator()) {
                continue;
            }
            int cx = MathHelper.floor(player.x / 16.0D);
            int cz = MathHelper.floor(player.z / 16.0D);
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    boolean border = dx == -8 || dx == 8 || dz == -8 || dz == 8;
                    ChunkPos cp = new ChunkPos(cx + dx, cz + dz);
                    if (!eligible.contains(cp)) {
                        count++;
                        if (!border && world.getWorldBorder().contains(cp)) {
                            eligible.add(cp);
                        }
                    }
                }
            }
        }
        return count;
    }

    public static int getMobcap(MobCategory type, int eligibleChunks) {
        return type.getCap() * eligibleChunks / 289;
    }
}
