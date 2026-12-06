package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTracker;
import net.minecraft.village.VillageCollection;
import net.minecraft.village.VillageSiege;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(WorldServer.class)
public abstract class WorldServerVillageMixin {
    @Shadow
    @Final
    private EntityTracker entityTracker;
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

    @Redirect(
            method = "updateBlocks()V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", remap = false)
    )
    private int kisde$enableStableLCGNetherEnd(Random rand, int bound) {
        World self = (World) (Object) this;
        if ((bound == 100000 || bound == 16)
                && SingleplayerCarpetSettings.isActiveForServerWorld(self)
                && SingleplayerCarpetSettings.enableStableLCGNetherEnd
                && self.provider.getDimensionType().getId() != 0) {
            return 1;
        }
        return rand.nextInt(bound);
    }

    @Inject(
            method = "canAddEntity(Lnet/minecraft/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Lorg/apache/logging/log4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", remap = false)
    )
    private void kisde$sendDuplicateEntitiesToClients(Entity entityIn, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.sendDuplicateEntitiesToClients) {
            this.entityTracker.track(entityIn);
        }
    }
}
