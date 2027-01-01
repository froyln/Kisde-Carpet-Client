package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.piston.PistonMoveStructureResolver;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(PistonMoveStructureResolver.class)
public abstract class BlockPistonStructureHelperMixin {
    @Shadow
    @Final
    private World world;

    @ModifyConstant(method = "addColumn", constant = @Constant(intValue = 12))
    private int kisde$customPushLimit(int original) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)) {
            return SingleplayerCarpetSettings.pushLimit;
        }
        return original;
    }
}
