package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Random;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    private World world;

    @Shadow
    @Final
    private List<BlockPos> affectedBlockPositions;

    @Redirect(
            method = "doExplosionA()V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", remap = false)
    )
    private float kisde$tntRandomRange(Random rand) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)
                && SingleplayerCarpetSettings.tntRandomRange >= 0.0D) {
            return (float) SingleplayerCarpetSettings.tntRandomRange;
        }
        return rand.nextFloat();
    }

    @Inject(method = "doExplosionB(Z)V", at = @At("HEAD"))
    private void kisde$explosionNoBlockDamage(boolean spawnParticles, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)
                && SingleplayerCarpetSettings.explosionNoBlockDamage) {
            this.affectedBlockPositions.clear();
        }
    }
}
