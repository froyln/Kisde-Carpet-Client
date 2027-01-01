package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrowEntity.class)
public abstract class EntityArrowChorusMixin extends Entity {
    protected EntityArrowChorusMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "onCollision(Lnet/minecraft/world/HitResult;)V", at = @At("HEAD"))
    private void kisde$chorusFruitShootable(HitResult raytraceResultIn, CallbackInfo ci) {
        if (raytraceResultIn == null
                || raytraceResultIn.type != HitResult.Type.BLOCK
                || !SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.chorusFruitShootable) {
            return;
        }
        BlockPos pos = raytraceResultIn.getPos();
        if (this.world.getBlockState(pos).getBlock() == Blocks.CHORUS_FLOWER) {
            this.world.breakBlock(pos, true);
        }
    }
}
