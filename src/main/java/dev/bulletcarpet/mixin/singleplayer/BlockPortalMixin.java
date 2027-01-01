package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.PortalBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PortalBlock.class)
public abstract class BlockPortalMixin {
    @Inject(
            method = "onEntityCollision(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Lnet/minecraft/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;onPortalCollision(Lnet/minecraft/util/math/BlockPos;)V"),
            cancellable = true
    )
    private void kisde$ignoreNetherPortal(World worldIn, BlockPos pos, BlockState state, Entity entityIn, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.ignoresPortal(entityIn)) {
            ci.cancel();
        }
    }
}
