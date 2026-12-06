package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldEntitySpawner.class)
public abstract class WorldEntitySpawnerMixin {
    @Redirect(
            method = "findChunksForSpawning(Lnet/minecraft/world/WorldServer;ZZZ)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;ceil(D)I")
    )
    private int kisde$18SpawningPackSize(double value, WorldServer worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldServerIn)
                && SingleplayerCarpetSettings._1_8Spawning) {
            return 4;
        }
        return MathHelper.ceil(value);
    }

    @Redirect(
            method = "findChunksForSpawning(Lnet/minecraft/world/WorldServer;ZZZ)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$optimizedDespawnRange(WorldServer worldServer, Entity entity) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldServer)
                && SingleplayerCarpetSettings.optimizedDespawnRange
                && entity instanceof EntityLiving) {
            EntityPlayer closest = worldServer.getClosestPlayerToEntity(entity, -1.0D);
            if (closest != null) {
                double dx = closest.posX - entity.posX;
                double dy = closest.posY - entity.posY;
                double dz = closest.posZ - entity.posZ;
                if (dx * dx + dy * dy + dz * dz > 16384.0D) {
                    entity.setDead();
                    return false;
                }
            }
        }
        return worldServer.spawnEntity(entity);
    }
}
