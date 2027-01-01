package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.TheEndChunkGenerator;
import net.minecraft.world.gen.structure.EndCityStructure;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(TheEndChunkGenerator.class)
public abstract class ChunkGeneratorEndShulkerMixin {
    @Shadow
    @Final
    private World world;

    @Shadow
    @Final
    private EndCityStructure endCity;

    @Inject(
            method = "getSpawnEntries(Lnet/minecraft/entity/living/mob/MobCategory;Lnet/minecraft/util/math/BlockPos;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$shulkerSpawningInEndCities(MobCategory creatureType, BlockPos pos,
                                                  CallbackInfoReturnable<List<Biome.SpawnEntry>> cir) {
        if (creatureType == MobCategory.MONSTER
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.shulkerSpawningInEndCities
                && this.endCity.isInside(pos)) {
            cir.setReturnValue(SingleplayerMixinState.SHULKER_SPAWN);
        }
    }
}
