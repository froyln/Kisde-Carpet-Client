package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerAbilities;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class EntityPlayerNoClipMixin extends LivingEntity {
    @Shadow
    public PlayerAbilities abilities;

    protected EntityPlayerNoClipMixin(World worldIn) {
        super(worldIn);
    }

    @Shadow
    public abstract boolean isCreative();

    @Inject(
            method = "tick()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/living/player/PlayerEntity;noClip:Z", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
    )
    private void kisde$creativeNoClip(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)
                && SingleplayerCarpetSettings.creativeNoClip
                && this.isCreative()
                && this.abilities.flying) {
            this.noClip = true;
            this.onGround = false;
        }
    }
}
