package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldServer;

import java.util.HashSet;
import java.util.Set;

public final class MobcapHelper {
    private MobcapHelper() {
    }

    public static int countEligibleSpawningChunks(WorldServer world) {
        Set<ChunkPos> eligible = new HashSet<>();
        int count = 0;
        for (EntityPlayer player : world.playerEntities) {
            if (player.isSpectator()) {
                continue;
            }
            int cx = MathHelper.floor(player.posX / 16.0D);
            int cz = MathHelper.floor(player.posZ / 16.0D);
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

    public static int getMobcap(EnumCreatureType type, int eligibleChunks) {
        return type.getMaxNumberOfCreature() * eligibleChunks / 289;
    }
}
