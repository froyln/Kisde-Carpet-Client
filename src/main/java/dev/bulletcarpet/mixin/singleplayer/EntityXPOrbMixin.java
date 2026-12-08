package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EntityXPOrb.class)
public abstract class EntityXPOrbMixin extends Entity {
    @Shadow
    public int xpValue;

    protected EntityXPOrbMixin(World worldIn) {
        super(worldIn);
    }

    @Redirect(
            method = "onCollideWithPlayer(Lnet/minecraft/entity/player/EntityPlayer;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;xpCooldown:I", opcode = Opcodes.PUTFIELD)
    )
    private void kisde$xpNoCooldown(EntityPlayer player, int value) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world) && SingleplayerCarpetSettings.xpNoCooldown) {
            player.xpCooldown = 0;
        } else {
            player.xpCooldown = value;
        }
    }

    @Inject(method = "onUpdate()V", at = @At("TAIL"))
    private void kisde$combineXPOrbs(CallbackInfo ci) {
        if (this.isDead
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.combineXPOrbs
                || (this.ticksExisted % 5 != 0)) {
            return;
        }
        List<EntityXPOrb> nearby = this.world.getEntitiesWithinAABB(
                EntityXPOrb.class, this.getEntityBoundingBox().grow(0.5D, 0.5D, 0.5D));
        for (EntityXPOrb other : nearby) {
            if (other != (Object) this && !other.isDead
                    && other.getXpValue() <= this.xpValue
                    && this.xpValue + other.getXpValue() <= Short.MAX_VALUE) {
                this.xpValue += other.getXpValue();
                other.setDead();
            }
        }
    }
}
