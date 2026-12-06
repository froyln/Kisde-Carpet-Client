package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerNoClipMixin extends EntityLivingBase {
    @Shadow
    public PlayerCapabilities capabilities;

    protected EntityPlayerNoClipMixin(World worldIn) {
        super(worldIn);
    }

    @Shadow
    public abstract boolean isCreative();

    @Shadow
    public abstract boolean isSpectator();

    @Redirect(
            method = "onUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;isSpectator()Z", ordinal = 0)
    )
    private boolean kisde$creativeNoClipFlag(EntityPlayer self) {
        return self.isSpectator()
                || (SingleplayerCarpetSettings.isActiveForWorld(this.world)
                && SingleplayerCarpetSettings.creativeNoClip
                && this.isCreative()
                && this.capabilities.isFlying);
    }

    @Redirect(
            method = "onUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;isSpectator()Z", ordinal = 1)
    )
    private boolean kisde$creativeNoClipGround(EntityPlayer self) {
        return self.isSpectator()
                || (SingleplayerCarpetSettings.isActiveForWorld(this.world)
                && SingleplayerCarpetSettings.creativeNoClip
                && this.isCreative()
                && this.capabilities.isFlying);
    }
}
