package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NaturalSpawner.class)
public abstract class WorldEntitySpawnerMixin {
    @Redirect(
            method = "tick(Lnet/minecraft/server/world/ServerWorld;ZZZ)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;ceil(D)I")
    )
    private int kisde$18SpawningPackSize(double value, ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldServerIn)
                && SingleplayerCarpetSettings._1_8Spawning) {
            return 4;
        }
        return MathHelper.ceil(value);
    }

    @Redirect(
            method = "tick(Lnet/minecraft/server/world/ServerWorld;ZZZ)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerWorld;addEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$optimizedDespawnRange(ServerWorld worldServer, Entity entity) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldServer)
                && SingleplayerCarpetSettings.optimizedDespawnRange
                && entity instanceof MobEntity) {
            PlayerEntity closest = worldServer.getNearestPlayer(entity, -1.0D);
            if (closest != null) {
                double dx = closest.x - entity.x;
                double dy = closest.y - entity.y;
                double dz = closest.z - entity.z;
                if (dx * dx + dy * dy + dz * dz > 16384.0D) {
                    entity.remove();
                    return false;
                }
            }
        }
        return worldServer.addEntity(entity);
    }
}
