package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Teleporter.class)
public abstract class TeleporterSuffocationMixin {
    @Shadow
    @Final
    private WorldServer world;

    @Inject(method = "placeInExistingPortal(Lnet/minecraft/entity/Entity;F)Z", at = @At("RETURN"))
    private void kisde$portalSuffocationFix(Entity entityIn, float rotationYaw, CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(cir.getReturnValue())
                || entityIn == null
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.portalSuffocationFix) {
            return;
        }
        BlockPos pos = new BlockPos(entityIn.posX, entityIn.posY, entityIn.posZ);
        if (this.world.getBlockState(pos).causesSuffocation() || this.world.getBlockState(pos.up()).causesSuffocation()) {
            double cx = Math.floor(entityIn.posX) + 0.5D;
            double cz = Math.floor(entityIn.posZ) + 0.5D;
            entityIn.setLocationAndAngles(cx, entityIn.posY, cz, entityIn.rotationYaw, entityIn.rotationPitch);
        }
    }
}
