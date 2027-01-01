package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldUpdatesMixin {

    @Inject(method = "updateNeighbors(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Z)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipNotifyNeighbors(BlockPos pos, Block blockType, boolean updateObservers, CallbackInfo ci) {
        World self = (World) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self)) {
            return;
        }
        if (SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
            return;
        }
        if (SingleplayerCarpetSettings.extendedConnectivity) {
            BlockPos posd = pos.down();
            self.neighborChanged(posd.west(), blockType, pos);
            self.neighborChanged(posd.east(), blockType, pos);
            self.neighborChanged(posd.down(), blockType, pos);
            self.neighborChanged(posd.north(), blockType, pos);
            self.neighborChanged(posd.south(), blockType, pos);
            if (updateObservers) {
                self.neighborStateChanged(posd.west(), blockType, posd);
                self.neighborStateChanged(posd.east(), blockType, posd);
                self.neighborStateChanged(posd.down(), blockType, posd);
                self.neighborStateChanged(posd.north(), blockType, posd);
                self.neighborStateChanged(posd.south(), blockType, posd);
            }
        }
    }

    @Inject(method = "updateNeighborsExcept(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/Direction;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipNotifyNeighborsExcept(BlockPos pos, Block blockType, Direction skipSide, CallbackInfo ci) {
        World self = (World) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self)) {
            return;
        }
        if (SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
            return;
        }
        if (SingleplayerCarpetSettings.extendedConnectivity) {
            BlockPos posd = pos.down();
            if (skipSide != Direction.WEST) {
                self.neighborChanged(posd.west(), blockType, posd);
            }
            if (skipSide != Direction.EAST) {
                self.neighborChanged(posd.east(), blockType, posd);
            }
            if (skipSide != Direction.DOWN) {
                self.neighborChanged(posd.down(), blockType, posd);
            }
            if (skipSide != Direction.NORTH) {
                self.neighborChanged(posd.north(), blockType, posd);
            }
            if (skipSide != Direction.SOUTH) {
                self.neighborChanged(posd.south(), blockType, posd);
            }
        }
    }

    @Redirect(
            method = "tickEntity(Lnet/minecraft/entity/Entity;Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;stopRiding()V")
    )
    private void kisde$dismountFix(Entity entity) {
        World self = (World) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self) && SingleplayerCarpetSettings.dismountFix) {
            SingleplayerMixinState.dismountRidingEntityBase(entity);
            return;
        }
        entity.stopRiding();
    }

    @Redirect(
            method = "tickEntities()V",
            at = @At(value = "INVOKE", target = "Ljava/util/List;removeAll(Ljava/util/Collection;)Z", remap = false)
    )
    private boolean kisde$optimizedTileEntityRemoval(java.util.List<?> list, java.util.Collection<?> toRemove) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.optimizedTileEntityRemoval
                && toRemove.size() > 1) {
            java.util.Set<Object> removeSet = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Object, Boolean>());
            removeSet.addAll(toRemove);
            return list.removeAll(removeSet);
        }
        return list.removeAll(toRemove);
    }

    @Redirect(
            method = "isUnobstructed(Lnet/minecraft/util/math/Box;Lnet/minecraft/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;hasSameVehicle(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$18SpawningCollision(Entity entity, Entity other) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings._1_8Spawning) {
            return true;
        }
        return entity.hasSameVehicle(other);
    }

    @Inject(method = "updateObservers(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipObserverUpdates(BlockPos pos, Block blockType, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
        }
    }

    @Inject(method = "updateNeighborComparators(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipComparatorUpdates(BlockPos pos, Block blockIn, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
        }
    }

    @Inject(method = "isSpawnChunk(II)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$disableSpawnChunks(int x, int z, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.disableSpawnChunks) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Redirect(
            method = "neighborChanged(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/BlockState;neighborChanged(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V")
    )
    private void kisde$updateSuppressionGuard(BlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        boolean active = SingleplayerCarpetSettings.isActiveForServerWorld(world);
        if (active && SingleplayerCarpetSettings.oreUpdateSuppressor && state.getBlock() == Blocks.EMERALD_ORE) {
            if (!SingleplayerCarpetSettings.updateSuppressionCrashFix) {
                throw new StackOverflowError("oreUpdateSuppressor");
            }
            if (!SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
                SingleplayerMixinState.LOGGER.info("Update suppression triggered by emerald ore at {}", pos);
            }
            return;
        }
        if (!active || !SingleplayerCarpetSettings.updateSuppressionCrashFix) {
            state.neighborChanged(world, pos, blockIn, fromPos);
            return;
        }
        try {
            state.neighborChanged(world, pos, blockIn, fromPos);
        } catch (StackOverflowError e) {
            if (!SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
                SingleplayerMixinState.LOGGER.warn("Update suppression caught at {}", pos, e);
            }
        } catch (ClassCastException e) {
            if (!SingleplayerCarpetSettings.castSuppressorCrashFix) {
                throw e;
            }
            if (!SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
                SingleplayerMixinState.LOGGER.warn("Cast suppressor caught at {}", pos, e);
            }
        }
    }
}
