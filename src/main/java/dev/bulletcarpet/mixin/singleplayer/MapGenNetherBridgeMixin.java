package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.world.gen.structure.FortressStructure;
import net.minecraft.world.gen.structure.StructureFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FortressStructure.class)
public abstract class MapGenNetherBridgeMixin extends StructureFeature {
    @Inject(method = "isFeatureChunk(II)Z", at = @At("HEAD"))
    private void kisde$netherRng(int chunkX, int chunkZ, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.netherRNG) {
            int i = chunkX >> 4;
            int j = chunkZ >> 4;
            this.world.random.setSeed((long) (i ^ j << 4) ^ this.world.getSeed());
        }
    }
}
