package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerTickMixin {
    @Shadow
    private long currentTime;

    @Shadow
    public abstract void tick();

    @ModifyConstant(method = "run()V", constant = @Constant(longValue = 50L))
    private long kisde$customTickInterval(long original) {
        return TickSpeedHelper.getTickIntervalMs((MinecraftServer) (Object) this);
    }

    @Redirect(
            method = "run()V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Thread;sleep(J)V")
    )
    private void kisde$skipSleepDuringWarp(long millis) throws InterruptedException {
        if (SingleplayerCarpetServer.isActiveFor((MinecraftServer) (Object) this) && TickSpeedHelper.isWarping()) {
            this.tick();
            this.currentTime = MinecraftServer.getCurrentTimeMillis();
            return;
        }
        Thread.sleep(millis);
    }
}
