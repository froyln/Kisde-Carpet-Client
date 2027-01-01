package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.CreativeOneHitKillHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class EntityPlayerSingleplayerMixin extends LivingEntity {
    protected EntityPlayerSingleplayerMixin(World worldIn) {
        super(worldIn);
    }

    @Shadow
    private boolean isBedWithinRange(BlockPos bedLocation, Direction facing) {
        return false;
    }

    @Shadow
    public abstract BlockPos getSpawnPoint();

    @Shadow
    public abstract boolean isRespawnForced();

    @Shadow
    public abstract void setSpawnPoint(BlockPos pos, boolean forced);

    @Shadow
    public abstract void addMessage(Text chatComponent, boolean actionBar);

    @Inject(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$creativeOneHitKill(Entity targetEntity, CallbackInfo ci) {
        if (CreativeOneHitKillHelper.attack((PlayerEntity) (Object) this, targetEntity)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "trySleep(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/entity/living/player/PlayerEntity$SleepAllowedStatus;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isSunny()Z")
    )
    private void kisde$bedSetSpawn(BlockPos bedLocation, CallbackInfoReturnable<PlayerEntity.SleepAllowedStatus> cir) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world) || !SingleplayerCarpetSettings.bedSetSpawn) {
            return;
        }
        Direction facing = this.world.getBlockState(bedLocation).get(HorizontalFacingBlock.FACING);
        if (this.isBedWithinRange(bedLocation, facing)) {
            if (!bedLocation.equals(this.getSpawnPoint()) || this.isRespawnForced()) {
                this.addMessage(new LiteralText("Respawn point set"), true);
            }
            this.setSpawnPoint(bedLocation, false);
        }
    }
}
