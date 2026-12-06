package dev.bulletcarpet.mixin.singleplayer;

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
}
