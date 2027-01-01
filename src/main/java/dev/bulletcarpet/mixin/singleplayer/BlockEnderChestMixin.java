package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnderChestBlock.class)
public abstract class BlockEnderChestMixin {
    @Redirect(
            method = "use(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/Direction;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/BlockState;isSolid()Z")
    )
    private boolean kisde$openEnderChestForcibly(BlockState aboveState, World worldIn, BlockPos pos, BlockState state,
                                                 PlayerEntity playerIn, InteractionHand hand, Direction facing,
                                                 float hitX, float hitY, float hitZ) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.creativeOpenContainerForcibly
                && playerIn.isCreative()) {
            return false;
        }
        return aboveState.isSolid();
    }
}
