package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(StructureBlockEntity.class)
public abstract class TileEntityStructureMixin extends BlockEntity {
    @ModifyConstant(method = "readNbt", constant = @Constant(intValue = 32))
    private int kisde$structureLimitPositive(int original) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)) {
            return SingleplayerCarpetSettings.structureBlockLimit;
        }
        return original;
    }

    @ModifyConstant(method = "readNbt", constant = @Constant(intValue = -32))
    private int kisde$structureLimitNegative(int original) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world)) {
            return -SingleplayerCarpetSettings.structureBlockLimit;
        }
        return original;
    }
}
