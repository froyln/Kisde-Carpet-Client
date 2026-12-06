package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockChest.class)
public abstract class BlockChestMixin {
    @Unique
    private static final ThreadLocal<Boolean> KISDE_IGNORE_OBSTRUCTION = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Redirect(
            method = "onBlockActivated(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockChest;getLockableContainer(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/ILockableContainer;")
    )
    private ILockableContainer kisde$openChestForcibly(BlockChest self, World worldIn, BlockPos pos,
                                                       World w, BlockPos p, IBlockState state, EntityPlayer playerIn,
                                                       EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        boolean force = SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.creativeOpenContainerForcibly
                && playerIn.isCreative();
        if (!force) {
            return self.getLockableContainer(worldIn, pos);
        }
        KISDE_IGNORE_OBSTRUCTION.set(Boolean.TRUE);
        try {
            return self.getContainer(worldIn, pos, true);
        } finally {
            KISDE_IGNORE_OBSTRUCTION.set(Boolean.FALSE);
        }
    }

    @Inject(method = "isBlocked(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$skipChestBlockedCheck(World worldIn, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(KISDE_IGNORE_OBSTRUCTION.get())) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
