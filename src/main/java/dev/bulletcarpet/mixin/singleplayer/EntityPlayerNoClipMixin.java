package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerNoClipMixin extends EntityLivingBase {
    @Shadow
    public PlayerCapabilities capabilities;

    protected EntityPlayerNoClipMixin(World worldIn) {
        super(worldIn);
    }

    @Shadow
    public abstract boolean isCreative();

    @Inject(
            method = "onUpdate()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;noClip:Z", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
    )
    private void kisde$creativeNoClip(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)
                && SingleplayerCarpetSettings.creativeNoClip
                && this.isCreative()
                && this.capabilities.isFlying) {
            this.noClip = true;
            this.onGround = false;
        }
    }
}
