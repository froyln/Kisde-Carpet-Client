package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.server.ServerPlayerInteractionManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerInteractionManager.class)
public abstract class PlayerInteractionCarefulBreakMixin {
    @Shadow
    public World world;

    @Shadow
    public ServerPlayerEntity player;

    @Unique
    private Entity kisde$previousBreaker;

    @Inject(method = "tryMineBlock(Lnet/minecraft/util/math/BlockPos;)Z", at = @At("HEAD"))
    private void kisde$beginCarefulBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.carefulBreak
                && this.player != null
                && this.player.isSneaking()
                && CarefulDropHelper.isBreakSubscribed(this.player.getUuid())) {
            this.kisde$previousBreaker = CarefulDropHelper.beginBreak(this.player);
        } else {
            this.kisde$previousBreaker = null;
        }
    }

    @Inject(method = "tryMineBlock(Lnet/minecraft/util/math/BlockPos;)Z", at = @At("RETURN"))
    private void kisde$endCarefulBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (this.kisde$previousBreaker != null || CarefulDropHelper.isBreaking()) {
            CarefulDropHelper.endBreak(this.kisde$previousBreaker);
            this.kisde$previousBreaker = null;
        }
    }
}
