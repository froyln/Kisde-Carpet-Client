package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.NextTickListEntryFix;
import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.server.EntityMap;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.village.SavedVillageData;
import net.minecraft.world.village.VillageSiege;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(ServerWorld.class)
public abstract class WorldServerVillageMixin {
    @Shadow
    @Final
    private EntityMap entityMap;
    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/village/SavedVillageData;tick()V")
    )
    private void kisde$tickVillages(SavedVillageData collection) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                || (TickSpeedHelper.processEntities
                && SingleplayerCarpetSettings.tickVillages
                && !SingleplayerCarpetSettings.freezeVillageChanges)) {
            collection.tick();
        }
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/village/VillageSiege;tick()V")
    )
    private void kisde$tickVillageSiege(VillageSiege siege) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                || (TickSpeedHelper.processEntities && SingleplayerCarpetSettings.tickVillages)) {
            siege.tick();
        }
    }

    @ModifyConstant(method = "tickEntities()V", constant = @Constant(intValue = 300))
    private int kisde$dimensionLoadingTimeout(int original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.dimensionLoading) {
            return Integer.MAX_VALUE;
        }
        return original;
    }

    @Redirect(
            method = "tickChunks()V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", remap = false)
    )
    private int kisde$enableStableLCGNetherEnd(Random rand, int bound) {
        World self = (World) (Object) this;
        if ((bound == 100000 || bound == 16)
                && SingleplayerCarpetSettings.isActiveForServerWorld(self)
                && SingleplayerCarpetSettings.enableStableLCGNetherEnd
                && self.dimension.getType().getId() != 0) {
            return 1;
        }
        return rand.nextInt(bound);
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void kisde$resetIttCounter(CallbackInfo ci) {
        ServerWorld self = (ServerWorld) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self)
                && SingleplayerCarpetSettings.limitITTupdates > 0
                && self.getServer().isOnSameThread()) {
            SingleplayerMixinState.limitITTCounter = 0;
        }
    }

    @Inject(
            method = "scheduleTick(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;tick(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Ljava/util/Random;)V"),
            cancellable = true
    )
    private void kisde$limitITTupdates(BlockPos pos, Block blockIn, int delay, int priority, CallbackInfo ci) {
        ServerWorld self = (ServerWorld) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self)
                && SingleplayerCarpetSettings.limitITTupdates > 0
                && self.getServer().isOnSameThread()) {
            SingleplayerMixinState.limitITTCounter++;
            if (SingleplayerMixinState.limitITTCounter > SingleplayerCarpetSettings.limitITTupdates) {
                ci.cancel();
            }
        }
    }

    @Redirect(
            method = "scheduleTick(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V",
            at = @At(value = "NEW", target = "net/minecraft/server/world/ScheduledTick")
    )
    private ScheduledTick kisde$doubleTileTickFixUpdate(BlockPos pos, Block block) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.doubleTileTickSchedulingFix) {
            return new NextTickListEntryFix<>(pos, block);
        }
        return new ScheduledTick(pos, block);
    }

    @Redirect(
            method = "loadScheduledTick(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V",
            at = @At(value = "NEW", target = "net/minecraft/server/world/ScheduledTick")
    )
    private ScheduledTick kisde$doubleTileTickFixSchedule(BlockPos pos, Block block) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.doubleTileTickSchedulingFix) {
            return new NextTickListEntryFix<>(pos, block);
        }
        return new ScheduledTick(pos, block);
    }

    @Inject(
            method = "canAddEntity(Lnet/minecraft/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Lorg/apache/logging/log4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", remap = false)
    )
    private void kisde$sendDuplicateEntitiesToClients(Entity entityIn, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.sendDuplicateEntitiesToClients) {
            this.entityMap.onEntityAdded(entityIn);
        }
    }
}
