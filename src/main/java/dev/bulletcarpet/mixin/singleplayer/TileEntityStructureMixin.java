package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(TileEntityStructure.class)
public abstract class TileEntityStructureMixin extends TileEntity {
    @ModifyConstant(method = "readFromNBT", constant = @Constant(intValue = 32))
    private int kisde$structureLimitPositive(int original) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)) {
            return SingleplayerCarpetSettings.structureBlockLimit;
        }
        return original;
    }

    @ModifyConstant(method = "readFromNBT", constant = @Constant(intValue = -32))
    private int kisde$structureLimitNegative(int original) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)) {
            return -SingleplayerCarpetSettings.structureBlockLimit;
        }
        return original;
    }
}
