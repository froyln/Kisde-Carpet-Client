package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class EntityFallingBlockMixin extends Entity {
    @Shadow
    private BlockState state;

    protected EntityFallingBlockMixin(World worldIn) {
        super(worldIn);
    }

    @Redirect(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/FallingBlockEntity;move(Lnet/minecraft/entity/MoverType;DDD)V")
    )
    private void kisde$fallingMovementOptimization(FallingBlockEntity self, MoverType type, double x, double y, double z) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.fallingMovementOptimization
                || this.getServer() == null) {
            this.move(type, x, y, z);
            return;
        }
        int tick = this.getServer().getTicks();
        double[] c = SingleplayerMixinState.FALLING_MOVE_CACHE;
        boolean[] cb = SingleplayerMixinState.FALLING_MOVE_BOOL_CACHE;
        if (SingleplayerMixinState.fallingMoveCacheTime == tick
                && SingleplayerMixinState.fallingMoveCacheDim == this.dimension
                && c[0] == this.x && c[1] == this.y && c[2] == this.z
                && c[3] == this.velocityX && c[4] == this.velocityY && c[5] == this.velocityZ) {
            this.setPosition(c[6], c[7], c[8]);
            this.velocityX = c[9];
            this.velocityY = c[10];
            this.velocityZ = c[11];
            this.collidingHorizontally = cb[0];
            this.onGround = cb[1];
            return;
        }
        c[0] = this.x;
        c[1] = this.y;
        c[2] = this.z;
        c[3] = this.velocityX;
        c[4] = this.velocityY;
        c[5] = this.velocityZ;
        SingleplayerMixinState.fallingMoveCacheTime = tick;
        SingleplayerMixinState.fallingMoveCacheDim = this.dimension;
        this.move(type, x, y, z);
        if (!this.removed) {
            c[6] = this.x;
            c[7] = this.y;
            c[8] = this.z;
            c[9] = this.velocityX;
            c[10] = this.velocityY;
            c[11] = this.velocityZ;
            cb[0] = this.collidingHorizontally;
            cb[1] = this.onGround;
        } else {
            c[0] = Double.MAX_VALUE;
        }
    }

    @Inject(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/FallingBlockEntity;move(Lnet/minecraft/entity/MoverType;DDD)V", shift = At.Shift.AFTER),
            cancellable = true
    )
    private void kisde$duplicationFixGravityBlocks(CallbackInfo ci) {
        if (this.removed
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.duplicationFixGravityBlocks) {
            ci.cancel();
        }
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void kisde$renewablePackedIce(CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                || !SingleplayerCarpetSettings.renewablePackedIce
                || !this.removed
                || this.state == null
                || this.state.getBlock() != Blocks.ANVIL) {
            return;
        }
        BlockPos below = new BlockPos(this).down();
        if (this.world.getBlockState(below).getBlock() == Blocks.ICE
                && this.world.getBlockState(below.down()).getBlock() == Blocks.ICE) {
            this.world.removeBlock(below);
            this.world.setBlockState(below.down(), Blocks.PACKED_ICE.defaultState(), 3);
        }
    }
}
