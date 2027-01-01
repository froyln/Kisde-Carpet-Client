package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityGuardianLightningMixin {
    @Shadow
    public World world;

    @Inject(method = "struckByLightning(Lnet/minecraft/entity/global/LightningBoltEntity;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$renewableElderGuardians(LightningBoltEntity lightningBolt, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof GuardianEntity)
                || self instanceof ElderGuardianEntity
                || self.removed
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.renewableElderGuardians) {
            return;
        }
        ElderGuardianEntity elder = new ElderGuardianEntity(this.world);
        elder.setPositionAndAngles(self.x, self.y, self.z, self.yaw, self.pitch);
        elder.setNoAi(((GuardianEntity) self).isNoAi());
        if (self.hasCustomName()) {
            elder.setCustomName(self.getCustomName());
            elder.setCustomNameVisible(self.isCustomNameVisible());
        }
        this.world.addEntity(elder);
        self.remove();
        ci.cancel();
    }
}
