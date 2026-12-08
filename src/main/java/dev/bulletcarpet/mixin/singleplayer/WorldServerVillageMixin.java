package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.NextTickListEntryFix;
import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTracker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillageCollection;
import net.minecraft.village.VillageSiege;
import net.minecraft.world.NextTickListEntry;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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
                || (TickSpeedHelper.processEntities
                && SingleplayerCarpetSettings.tickVillages
                && !SingleplayerCarpetSettings.freezeVillageChanges)) {
            collection.tick();
        }
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/village/VillageSiege;tick()V")
    )
    private void kisde$tickVillageSiege(VillageSiege siege) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                || (TickSpeedHelper.processEntities && SingleplayerCarpetSettings.tickVillages)) {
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

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void kisde$resetIttCounter(CallbackInfo ci) {
        WorldServer self = (WorldServer) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self)
                && SingleplayerCarpetSettings.limitITTupdates > 0
                && self.getMinecraftServer().isCallingFromMinecraftThread()) {
            SingleplayerMixinState.limitITTCounter = 0;
        }
    }

    @Inject(
            method = "updateBlockTick(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;updateTick(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Ljava/util/Random;)V"),
            cancellable = true
    )
    private void kisde$limitITTupdates(BlockPos pos, Block blockIn, int delay, int priority, CallbackInfo ci) {
        WorldServer self = (WorldServer) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self)
                && SingleplayerCarpetSettings.limitITTupdates > 0
                && self.getMinecraftServer().isCallingFromMinecraftThread()) {
            SingleplayerMixinState.limitITTCounter++;
            if (SingleplayerMixinState.limitITTCounter > SingleplayerCarpetSettings.limitITTupdates) {
                ci.cancel();
            }
        }
    }

    @Redirect(
            method = "updateBlockTick(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V",
            at = @At(value = "NEW", target = "net/minecraft/world/NextTickListEntry")
    )
    private NextTickListEntry kisde$doubleTileTickFixUpdate(BlockPos pos, Block block) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.doubleTileTickSchedulingFix) {
            return new NextTickListEntryFix<>(pos, block);
        }
        return new NextTickListEntry(pos, block);
    }

    @Redirect(
            method = "scheduleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V",
            at = @At(value = "NEW", target = "net/minecraft/world/NextTickListEntry")
    )
    private NextTickListEntry kisde$doubleTileTickFixSchedule(BlockPos pos, Block block) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.doubleTileTickSchedulingFix) {
            return new NextTickListEntryFix<>(pos, block);
        }
        return new NextTickListEntry(pos, block);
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
