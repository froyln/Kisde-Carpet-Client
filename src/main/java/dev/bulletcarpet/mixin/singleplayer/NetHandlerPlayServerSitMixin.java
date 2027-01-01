package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.PlayerControlHelper;
import dev.bulletcarpet.singleplayer.helpers.PlayerSitHelper;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class NetHandlerPlayServerSitMixin {
    @Shadow
    public ServerPlayerEntity player;

    @Redirect(
            method = "handlePlayerMovementAction(Lnet/minecraft/network/packet/c2s/play/PlayerMovementActionC2SPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;setSneaking(Z)V")
    )
    private void kisde$handlePlayerSitSneak(ServerPlayerEntity player, boolean sneaking) {
        PlayerSitHelper.setSneaking(player, sneaking);
    }

    @Redirect(
            method = "handlePlayerInput(Lnet/minecraft/network/packet/c2s/play/PlayerInputC2SPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;setPlayerInput(FFZZ)V")
    )
    private void kisde$handlePlayerSitInput(ServerPlayerEntity player, float strafe, float forward,
                                            boolean jumping, boolean sneaking, PlayerInputC2SPacket packetIn) {
        player.setPlayerInput(strafe, forward, jumping, PlayerSitHelper.inputSneaking(player, sneaking));
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void kisde$tickPlayerControl(CallbackInfo ci) {
        PlayerControlHelper.tick((ServerPlayNetworkHandler) (Object) this);
    }

    @Inject(method = "onDisconnect(Lnet/minecraft/text/Text;)V", at = @At("HEAD"))
    private void kisde$cleanupSeatOnDisconnect(Text reason, CallbackInfo ci) {
        if (this.player != null) {
            PlayerControlHelper.stop(this.player, false);
            PlayerSitHelper.remove(this.player);
        }
    }
}
