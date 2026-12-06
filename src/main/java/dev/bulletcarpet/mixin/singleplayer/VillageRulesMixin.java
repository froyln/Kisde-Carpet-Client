package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

@Mixin(Village.class)
public abstract class VillageRulesMixin {
    @Shadow
    private World world;

    @Shadow
    private int numIronGolems;

    @ModifyConstant(method = "removeDeadAndOutOfRangeDoors()V", constant = @Constant(intValue = 1200))
    private int kisde$doorDeregistrationTime(int original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)) {
            return SingleplayerCarpetSettings.doorDeregistrationTime;
        }
        return original;
    }

    @Redirect(
            method = "tick(I)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/village/Village;numIronGolems:I", opcode = Opcodes.GETFIELD)
    )
    private int kisde$golemCap(Village village) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world) && !SingleplayerCarpetSettings.golemCap) {
            return 0;
        }
        return this.numIronGolems;
    }

    @Redirect(
            method = "tick(I)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", remap = false)
    )
    private int kisde$golemRngTick(Random rand, int bound) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)) {
            if (SingleplayerCarpetSettings.extremeBehaviours && bound == 7000) {
                return rand.nextInt(2);
            }
            if (SingleplayerCarpetSettings.golemRNG) {
                return SingleplayerMixinState.GOLEM_RNG.nextInt(bound);
            }
        }
        return rand.nextInt(bound);
    }

    @Redirect(
            method = "findRandomSpawnPos(Lnet/minecraft/util/math/BlockPos;III)Lnet/minecraft/util/math/Vec3d;",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", remap = false)
    )
    private int kisde$golemRngPos(Random rand, int bound) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.golemRNG) {
            return SingleplayerMixinState.GOLEM_RNG.nextInt(bound);
        }
        return rand.nextInt(bound);
    }
}
