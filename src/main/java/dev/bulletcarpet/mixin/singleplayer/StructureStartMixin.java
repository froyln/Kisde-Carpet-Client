package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.gen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureStart.class)
public abstract class StructureStartMixin {
    @Shadow
    protected abstract void updateBoundingBox();

    @Inject(method = "writeStructureComponentsToNBT(II)Lnet/minecraft/nbt/NBTTagCompound;", at = @At("HEAD"))
    private void kisde$boundingBoxFix(int chunkX, int chunkZ, CallbackInfoReturnable<NBTTagCompound> cir) {
        if (SingleplayerCarpetSettings.boundingBoxFix) {
            this.updateBoundingBox();
        }
    }
}
