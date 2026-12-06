package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.village.VillageCollection;
import net.minecraft.village.VillageSiege;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldServer.class)
public abstract class WorldServerVillageMixin {
    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/village/VillageCollection;tick()V")
    )
    private void kisde$tickVillages(VillageCollection collection) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                || (SingleplayerCarpetSettings.tickVillages && !SingleplayerCarpetSettings.freezeVillageChanges)) {
            collection.tick();
        }
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/village/VillageSiege;tick()V")
    )
    private void kisde$tickVillageSiege(VillageSiege siege) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                || SingleplayerCarpetSettings.tickVillages) {
            siege.tick();
        }
    }

    @ModifyConstant(method = "updateEntities()V", constant = @Constant(intValue = 300))
    private int kisde$dimensionLoadingTimeout(int original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.dimensionLoading) {
            return Integer.MAX_VALUE;
        }
        return original;
    }
}
