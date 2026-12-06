package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillageCollection;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(VillageCollection.class)
public abstract class VillageCollectionMixin {
    @Shadow
    private World world;

    @Shadow
    @Final
    private List<BlockPos> villagerPositionsList;

    @Shadow
    protected abstract void addDoorsAround(BlockPos central);

    @ModifyConstant(method = "addToVillagerPositionList(Lnet/minecraft/util/math/BlockPos;)V", constant = @Constant(intValue = 64))
    private int kisde$villagerQueueLength(int original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)) {
            return SingleplayerCarpetSettings.villagerQueueLength;
        }
        return original;
    }

    @Inject(method = "dropOldestVillagerPosition()V", at = @At("HEAD"))
    private void kisde$disableVillagerQueue(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.disableVillagerQueue) {
            while (!this.villagerPositionsList.isEmpty()) {
                this.addDoorsAround(this.villagerPositionsList.remove(0));
            }
        }
    }
}
