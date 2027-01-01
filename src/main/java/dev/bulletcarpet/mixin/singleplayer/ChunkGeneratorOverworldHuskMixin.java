package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;
import net.minecraft.world.gen.structure.TempleStructure;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(OverworldChunkGenerator.class)
public abstract class ChunkGeneratorOverworldHuskMixin {
    @Shadow
    @Final
    private World world;

    @Shadow
    @Final
    private TempleStructure witchHut;

    @Inject(
            method = "getSpawnEntries(Lnet/minecraft/entity/living/mob/MobCategory;Lnet/minecraft/util/math/BlockPos;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$huskSpawningInTemples(MobCategory creatureType, BlockPos pos,
                                             CallbackInfoReturnable<List<Biome.SpawnEntry>> cir) {
        if (creatureType == MobCategory.MONSTER
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.huskSpawningInTemples
                && this.world.getBiome(pos) == Biomes.DESERT
                && this.witchHut.isInside(pos)) {
            cir.setReturnValue(SingleplayerMixinState.HUSK_SPAWN);
        }
    }
}
