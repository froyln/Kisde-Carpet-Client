package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChestBlock.class)
public abstract class BlockChestMixin {
    @Redirect(
            method = "use(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/Direction;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/ChestBlock;getMenuProvider(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/inventory/menu/LockableMenuProvider;")
    )
    private LockableMenuProvider kisde$openChestForcibly(ChestBlock self, World worldIn, BlockPos pos,
                                                       World w, BlockPos p, BlockState state, PlayerEntity playerIn,
                                                       InteractionHand hand, Direction facing, float hitX, float hitY, float hitZ) {
        boolean force = SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.creativeOpenContainerForcibly
                && playerIn.isCreative();
        if (!force) {
            return self.getMenuProvider(worldIn, pos);
        }
        SingleplayerMixinState.IGNORE_CHEST_OBSTRUCTION.set(Boolean.TRUE);
        try {
            return self.getCombinedMenuProvider(worldIn, pos, true);
        } finally {
            SingleplayerMixinState.IGNORE_CHEST_OBSTRUCTION.set(Boolean.FALSE);
        }
    }

    @Inject(method = "isLocked(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$skipChestBlockedCheck(World worldIn, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(SingleplayerMixinState.IGNORE_CHEST_OBSTRUCTION.get())) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
