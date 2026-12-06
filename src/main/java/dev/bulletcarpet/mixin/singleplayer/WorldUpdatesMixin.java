package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldUpdatesMixin {

    @Inject(method = "notifyNeighborsOfStateChange(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Z)V", at = @At("HEAD"), cancellable = true)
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
                self.observedNeighborChanged(posd.west(), blockType, posd);
                self.observedNeighborChanged(posd.east(), blockType, posd);
                self.observedNeighborChanged(posd.down(), blockType, posd);
                self.observedNeighborChanged(posd.north(), blockType, posd);
                self.observedNeighborChanged(posd.south(), blockType, posd);
            }
        }
    }

    @Inject(method = "notifyNeighborsOfStateExcept(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/EnumFacing;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipNotifyNeighborsExcept(BlockPos pos, Block blockType, EnumFacing skipSide, CallbackInfo ci) {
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
            if (skipSide != EnumFacing.WEST) {
                self.neighborChanged(posd.west(), blockType, posd);
            }
            if (skipSide != EnumFacing.EAST) {
                self.neighborChanged(posd.east(), blockType, posd);
            }
            if (skipSide != EnumFacing.DOWN) {
                self.neighborChanged(posd.down(), blockType, posd);
            }
            if (skipSide != EnumFacing.NORTH) {
                self.neighborChanged(posd.north(), blockType, posd);
            }
            if (skipSide != EnumFacing.SOUTH) {
                self.neighborChanged(posd.south(), blockType, posd);
            }
        }
    }

    @Redirect(
            method = "updateEntityWithOptionalForce(Lnet/minecraft/entity/Entity;Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;dismountRidingEntity()V")
    )
    private void kisde$dismountFix(Entity entity) {
        World self = (World) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self) && SingleplayerCarpetSettings.dismountFix) {
            EntityRidingAccessor accessor = (EntityRidingAccessor) entity;
            Entity mount = accessor.kisde$getRidingEntity();
            if (mount != null) {
                accessor.kisde$setRidingEntity(null);
                ((EntityRidingAccessor) mount).kisde$removePassenger(entity);
            }
            return;
        }
        entity.dismountRidingEntity();
    }

    @Redirect(
            method = "updateEntities()V",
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
            method = "checkNoEntityCollision(Lnet/minecraft/util/math/AxisAlignedBB;Lnet/minecraft/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isRidingSameEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean kisde$18SpawningCollision(Entity entity, Entity other) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings._1_8Spawning) {
            return true;
        }
        return entity.isRidingSameEntity(other);
    }

    @Inject(method = "updateObservingBlocksAt(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$skipObserverUpdates(BlockPos pos, Block blockType, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && SingleplayerCarpetSettings.totallyNoBlockUpdates) {
            ci.cancel();
        }
    }

    @Inject(method = "updateComparatorOutputLevel(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V", at = @At("HEAD"), cancellable = true)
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
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/IBlockState;neighborChanged(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V")
    )
    private void kisde$updateSuppressionGuard(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        boolean active = SingleplayerCarpetSettings.isActiveForServerWorld(world);
        if (active && SingleplayerCarpetSettings.oreUpdateSuppressor && state.getBlock() == Blocks.EMERALD_ORE) {
            if (!SingleplayerCarpetSettings.updateSuppressionCrashFix) {
                throw new StackOverflowError("oreUpdateSuppressor");
            }
            if (SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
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
            if (SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
                SingleplayerMixinState.LOGGER.info("Update suppression caught at {}", pos);
            } else {
                SingleplayerMixinState.LOGGER.warn("Update suppression caught at {}", pos, e);
            }
        } catch (ClassCastException e) {
            if (!SingleplayerCarpetSettings.castSuppressorCrashFix) {
                throw e;
            }
            if (SingleplayerCarpetSettings.disableUpdateSuppressionLogging) {
                SingleplayerMixinState.LOGGER.info("Cast suppressor caught at {}", pos);
            } else {
                SingleplayerMixinState.LOGGER.warn("Cast suppressor caught at {}", pos, e);
            }
        }
    }
}
