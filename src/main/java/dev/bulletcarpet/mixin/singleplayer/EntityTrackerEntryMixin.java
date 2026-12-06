package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityTrackerEntry.class)
public abstract class EntityTrackerEntryMixin {
    @Shadow
    @Final
    private Entity trackedEntity;

    @Shadow
    @Final
    private int range;

    @Redirect(
            method = "isVisibleTo(Lnet/minecraft/entity/player/EntityPlayerMP;)Z",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityTrackerEntry;range:I", opcode = Opcodes.GETFIELD)
    )
    private int kisde$entityTrackerFix(EntityTrackerEntry self) {
        if (this.trackedEntity != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.trackedEntity.world)
                && SingleplayerCarpetSettings.entityTrackerFix
                && (this.trackedEntity instanceof EntityMinecart || this.trackedEntity instanceof EntityBoat)) {
            for (Entity passenger : this.trackedEntity.getPassengers()) {
                if (passenger instanceof EntityPlayer) {
                    return 512;
                }
            }
        }
        return this.range;
    }
}
