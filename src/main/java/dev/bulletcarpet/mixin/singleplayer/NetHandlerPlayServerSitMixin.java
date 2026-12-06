package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.PlayerControlHelper;
import dev.bulletcarpet.singleplayer.helpers.PlayerSitHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.CPacketInput;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerPlayServerSitMixin {
    @Shadow
    public EntityPlayerMP player;

    @Redirect(
            method = "processEntityAction(Lnet/minecraft/network/play/client/CPacketEntityAction;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;setSneaking(Z)V")
    )
    private void kisde$handlePlayerSitSneak(EntityPlayerMP player, boolean sneaking) {
        PlayerSitHelper.setSneaking(player, sneaking);
    }

    @Redirect(
            method = "processInput(Lnet/minecraft/network/play/client/CPacketInput;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;setEntityActionState(FFZZ)V")
    )
    private void kisde$handlePlayerSitInput(EntityPlayerMP player, float strafe, float forward,
                                            boolean jumping, boolean sneaking, CPacketInput packetIn) {
        player.setEntityActionState(strafe, forward, jumping, PlayerSitHelper.inputSneaking(player, sneaking));
    }

    @Inject(method = "update()V", at = @At("TAIL"))
    private void kisde$tickPlayerControl(CallbackInfo ci) {
        PlayerControlHelper.tick((NetHandlerPlayServer) (Object) this);
    }

    @Inject(method = "onDisconnect(Lnet/minecraft/util/text/ITextComponent;)V", at = @At("HEAD"))
    private void kisde$cleanupSeatOnDisconnect(ITextComponent reason, CallbackInfo ci) {
        if (this.player != null) {
            PlayerControlHelper.stop(this.player, false);
            PlayerSitHelper.remove(this.player);
        }
    }
}
