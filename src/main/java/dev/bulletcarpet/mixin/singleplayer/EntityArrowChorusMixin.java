package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityArrow.class)
public abstract class EntityArrowChorusMixin extends Entity {
    protected EntityArrowChorusMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "onHit(Lnet/minecraft/util/math/RayTraceResult;)V", at = @At("HEAD"))
    private void kisde$chorusFruitShootable(RayTraceResult raytraceResultIn, CallbackInfo ci) {
        if (raytraceResultIn == null
                || raytraceResultIn.typeOfHit != RayTraceResult.Type.BLOCK
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.chorusFruitShootable) {
            return;
        }
        BlockPos pos = raytraceResultIn.getBlockPos();
        if (this.world.getBlockState(pos).getBlock() == Blocks.CHORUS_FLOWER) {
            this.world.destroyBlock(pos, true);
        }
    }
}
