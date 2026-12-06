package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityShulker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.ChunkGeneratorEnd;
import net.minecraft.world.gen.structure.MapGenEndCity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

@Mixin(ChunkGeneratorEnd.class)
public abstract class ChunkGeneratorEndShulkerMixin {
    @Shadow
    @Final
    private World world;

    @Shadow
    @Final
    private MapGenEndCity endCityGen;

    @Unique
    private static final List<Biome.SpawnListEntry> KISDE_SHULKER_SPAWN =
            Collections.singletonList(new Biome.SpawnListEntry(EntityShulker.class, 10, 4, 4));

    @Inject(
            method = "getPossibleCreatures(Lnet/minecraft/entity/EnumCreatureType;Lnet/minecraft/util/math/BlockPos;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$shulkerSpawningInEndCities(EnumCreatureType creatureType, BlockPos pos,
                                                  CallbackInfoReturnable<List<Biome.SpawnListEntry>> cir) {
        if (creatureType == EnumCreatureType.MONSTER
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.shulkerSpawningInEndCities
                && this.endCityGen.isInsideStructure(pos)) {
            cir.setReturnValue(KISDE_SHULKER_SPAWN);
        }
    }
}
