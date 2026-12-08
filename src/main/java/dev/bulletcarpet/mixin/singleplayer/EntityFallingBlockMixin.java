package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityFallingBlock.class)
public abstract class EntityFallingBlockMixin extends Entity {
    @Shadow
    private IBlockState fallTile;

    protected EntityFallingBlockMixin(World worldIn) {
        super(worldIn);
    }

    @Redirect(
            method = "onUpdate()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityFallingBlock;move(Lnet/minecraft/entity/MoverType;DDD)V")
    )
    private void kisde$fallingMovementOptimization(EntityFallingBlock self, MoverType type, double x, double y, double z) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.fallingMovementOptimization
                || this.getServer() == null) {
            this.move(type, x, y, z);
            return;
        }
        int tick = this.getServer().getTickCounter();
        double[] c = SingleplayerMixinState.FALLING_MOVE_CACHE;
        boolean[] cb = SingleplayerMixinState.FALLING_MOVE_BOOL_CACHE;
        if (SingleplayerMixinState.fallingMoveCacheTime == tick
                && SingleplayerMixinState.fallingMoveCacheDim == this.dimension
                && c[0] == this.posX && c[1] == this.posY && c[2] == this.posZ
                && c[3] == this.motionX && c[4] == this.motionY && c[5] == this.motionZ) {
            this.setPosition(c[6], c[7], c[8]);
            this.motionX = c[9];
            this.motionY = c[10];
            this.motionZ = c[11];
            this.collidedHorizontally = cb[0];
            this.onGround = cb[1];
            return;
        }
        c[0] = this.posX;
        c[1] = this.posY;
        c[2] = this.posZ;
        c[3] = this.motionX;
        c[4] = this.motionY;
        c[5] = this.motionZ;
        SingleplayerMixinState.fallingMoveCacheTime = tick;
        SingleplayerMixinState.fallingMoveCacheDim = this.dimension;
        this.move(type, x, y, z);
        if (!this.isDead) {
            c[6] = this.posX;
            c[7] = this.posY;
            c[8] = this.posZ;
            c[9] = this.motionX;
            c[10] = this.motionY;
            c[11] = this.motionZ;
            cb[0] = this.collidedHorizontally;
            cb[1] = this.onGround;
        } else {
            c[0] = Double.MAX_VALUE;
        }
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
