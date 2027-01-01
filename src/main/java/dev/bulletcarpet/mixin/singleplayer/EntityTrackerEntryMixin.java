package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.server.TrackedEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TrackedEntity.class)
public abstract class EntityTrackerEntryMixin {
    @Shadow
    @Final
    private Entity entity;

    @Shadow
    @Final
    private int trackingRange;

    @Redirect(
            method = "broadcastTo(Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;)Z",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/TrackedEntity;trackingRange:I", opcode = Opcodes.GETFIELD)
    )
    private int kisde$entityTrackerFix(TrackedEntity self) {
        if (this.entity != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.entity.world)
                && SingleplayerCarpetSettings.entityTrackerFix
                && (this.entity instanceof MinecartEntity || this.entity instanceof BoatEntity)) {
            for (Entity passenger : this.entity.getPassengers()) {
                if (passenger instanceof PlayerEntity) {
                    return 512;
                }
            }
        }
        return this.trackingRange;
    }
}
