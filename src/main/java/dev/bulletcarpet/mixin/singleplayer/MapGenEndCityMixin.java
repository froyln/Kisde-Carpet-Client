package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenEndCity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

@Mixin(MapGenEndCity.class)
public abstract class MapGenEndCityMixin {
    @Redirect(
            method = "canSpawnStructureAtCoords(II)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setRandomSeed(III)Ljava/util/Random;")
    )
    private Random kisde$endRng(World world, int chunkX, int chunkZ, int seed) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && SingleplayerCarpetSettings.endRNG) {
            return SingleplayerMixinState.setEndRngSeed(chunkX, chunkZ, seed);
        }
        return world.setRandomSeed(chunkX, chunkZ, seed);
    }
}
