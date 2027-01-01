package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.village.SavedVillageData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(SavedVillageData.class)
public abstract class VillageCollectionMixin {
    @Shadow
    private World world;

    @Shadow
    @Final
    private List<BlockPos> pendingUpdates;

    @Shadow
    protected abstract void addOrUpdateDoorsAround(BlockPos central);

    @ModifyConstant(method = "markForUpdate(Lnet/minecraft/util/math/BlockPos;)V", constant = @Constant(intValue = 64))
    private int kisde$villagerQueueLength(int original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)) {
            return SingleplayerCarpetSettings.villagerQueueLength;
        }
        return original;
    }

    @Inject(method = "runPendingUpdate()V", at = @At("HEAD"))
    private void kisde$disableVillagerQueue(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.disableVillagerQueue) {
            while (!this.pendingUpdates.isEmpty()) {
                this.addOrUpdateDoorsAround(this.pendingUpdates.remove(0));
            }
        }
    }
}
