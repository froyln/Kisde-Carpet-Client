package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityFallingBlock.class)
public abstract class EntityFallingBlockMixin extends Entity {
    @Shadow
    private IBlockState fallTile;

    protected EntityFallingBlockMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(
            method = "onUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityFallingBlock;move(Lnet/minecraft/entity/MoverType;DDD)V", shift = At.Shift.AFTER),
            cancellable = true
    )
    private void kisde$duplicationFixGravityBlocks(CallbackInfo ci) {
        if (this.isDead
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.duplicationFixGravityBlocks) {
            ci.cancel();
        }
    }

    @Inject(method = "onUpdate()V", at = @At("TAIL"))
    private void kisde$renewablePackedIce(CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.renewablePackedIce
                || !this.isDead
                || this.fallTile == null
                || this.fallTile.getBlock() != Blocks.ANVIL) {
            return;
        }
        BlockPos below = new BlockPos(this).down();
        if (this.world.getBlockState(below).getBlock() == Blocks.ICE
                && this.world.getBlockState(below.down()).getBlock() == Blocks.ICE) {
            this.world.setBlockToAir(below);
            this.world.setBlockState(below.down(), Blocks.PACKED_ICE.getDefaultState(), 3);
        }
    }
}
