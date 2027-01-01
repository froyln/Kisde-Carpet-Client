package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.PortalForcer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PortalForcer.class)
public abstract class TeleporterSuffocationMixin {
    @Shadow
    @Final
    private ServerWorld world;

    @Inject(method = "findNetherPortal(Lnet/minecraft/entity/Entity;F)Z", at = @At("RETURN"))
    private void kisde$portalSuffocationFix(Entity entityIn, float rotationYaw, CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue())
                || entityIn == null
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.portalSuffocationFix) {
            return;
        }
        BlockPos pos = new BlockPos(entityIn.x, entityIn.y, entityIn.z);
        if (this.world.getBlockState(pos).isViewBlocking() || this.world.getBlockState(pos.up()).isViewBlocking()) {
            double cx = Math.floor(entityIn.x) + 0.5D;
            double cz = Math.floor(entityIn.z) + 0.5D;
            entityIn.setPositionAndAngles(cx, entityIn.y, cz, entityIn.yaw, entityIn.pitch);
        }
    }
}
