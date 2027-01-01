package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ExperienceOrbEntity.class)
public abstract class EntityXPOrbMixin extends Entity {
    @Shadow
    public int xp;

    protected EntityXPOrbMixin(World worldIn) {
        super(worldIn);
    }

    @Redirect(
            method = "onPlayerCollision(Lnet/minecraft/entity/living/player/PlayerEntity;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/living/player/PlayerEntity;xpCooldown:I", opcode = Opcodes.PUTFIELD)
    )
    private void kisde$xpNoCooldown(PlayerEntity player, int value) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world) && SingleplayerCarpetSettings.xpNoCooldown) {
            player.xpCooldown = 0;
        } else {
            player.xpCooldown = value;
        }
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void kisde$combineXPOrbs(CallbackInfo ci) {
        if (this.removed
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.combineXPOrbs
                || (this.ticks % 5 != 0)) {
            return;
        }
        List<ExperienceOrbEntity> nearby = this.world.getEntitiesOfType(
                ExperienceOrbEntity.class, this.getShape().grown(0.5D, 0.5D, 0.5D));
        for (ExperienceOrbEntity other : nearby) {
            if (other != (Object) this && !other.removed
                    && other.getXp() <= this.xp
                    && this.xp + other.getXp() <= Short.MAX_VALUE) {
                this.xp += other.getXp();
                other.remove();
            }
        }
    }
}
