package dev.bulletcarpet.mixin.singleplayer;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StructureBlockEntity.class)
public abstract class TileEntityStructureMixin extends BlockEntity {
    // Works together with Carpet Client and Tweakeroo, which change the same limit; the default rule value leaves it to them
    @ModifyExpressionValue(method = "readNbt", at = @At(value = "CONSTANT", args = "intValue=32"))
    private int kisde$structureLimitPositive(int original) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world) && SingleplayerCarpetSettings.structureBlockLimit != 32) {
            return SingleplayerCarpetSettings.structureBlockLimit;
        }
        return original;
    }

    @ModifyExpressionValue(method = "readNbt", at = @At(value = "CONSTANT", args = "intValue=-32"))
    private int kisde$structureLimitNegative(int original) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world) && SingleplayerCarpetSettings.structureBlockLimit != 32) {
            return -SingleplayerCarpetSettings.structureBlockLimit;
        }
        return original;
    }
}
