package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.CreativeOneHitKillHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerSingleplayerMixin extends EntityLivingBase {
    protected EntityPlayerSingleplayerMixin(World worldIn) {
        super(worldIn);
    }

    @Shadow
    private boolean bedInRange(BlockPos bedLocation, EnumFacing facing) {
        return false;
    }

    @Shadow
    public abstract BlockPos getBedLocation();

    @Shadow
    public abstract boolean isSpawnForced();

    @Shadow
    public abstract void setSpawnPoint(BlockPos pos, boolean forced);

    @Shadow
    public abstract void sendStatusMessage(ITextComponent chatComponent, boolean actionBar);

    @Inject(method = "attackTargetEntityWithCurrentItem(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$creativeOneHitKill(Entity targetEntity, CallbackInfo ci) {
        if (CreativeOneHitKillHelper.attack((EntityPlayer) (Object) this, targetEntity)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "trySleep(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/entity/player/EntityPlayer$SleepResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isDaytime()Z")
    )
    private void kisde$bedSetSpawn(BlockPos bedLocation, CallbackInfoReturnable<EntityPlayer.SleepResult> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world) || !SingleplayerCarpetSettings.bedSetSpawn) {
            return;
        }
        EnumFacing facing = this.world.getBlockState(bedLocation).getValue(BlockHorizontal.FACING);
        if (this.bedInRange(bedLocation, facing)) {
            if (!bedLocation.equals(this.getBedLocation()) || this.isSpawnForced()) {
                this.sendStatusMessage(new TextComponentString("Respawn point set"), true);
            }
            this.setSpawnPoint(bedLocation, false);
        }
    }
}
