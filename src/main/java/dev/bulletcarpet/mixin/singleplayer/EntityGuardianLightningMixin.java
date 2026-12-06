package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityElderGuardian;
import net.minecraft.entity.monster.EntityGuardian;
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

    @Inject(method = "onStruckByLightning(Lnet/minecraft/entity/effect/EntityLightningBolt;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$renewableElderGuardians(EntityLightningBolt lightningBolt, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof EntityGuardian)
                || self instanceof EntityElderGuardian
                || self.isDead
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.renewableElderGuardians) {
            return;
        }
        EntityElderGuardian elder = new EntityElderGuardian(this.world);
        elder.setLocationAndAngles(self.posX, self.posY, self.posZ, self.rotationYaw, self.rotationPitch);
        elder.setNoAI(((EntityGuardian) self).isAIDisabled());
        if (self.hasCustomName()) {
            elder.setCustomNameTag(self.getCustomNameTag());
            elder.setAlwaysRenderNameTag(self.getAlwaysRenderNameTag());
        }
        this.world.spawnEntity(elder);
        self.setDead();
        ci.cancel();
    }
}
