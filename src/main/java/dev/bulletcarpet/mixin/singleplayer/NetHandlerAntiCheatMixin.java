package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.CPacketClickWindow;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerAntiCheatMixin {
    @Shadow
    public EntityPlayerMP player;

    @ModifyConstant(method = "processPlayer", constant = @Constant(floatValue = 100.0F))
    private float kisde$antiCheatWalkSpeed(float original) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.antiCheatSpeed) {
            return Float.MAX_VALUE;
        }
        return original;
    }

    @ModifyConstant(method = "processPlayer", constant = @Constant(floatValue = 300.0F))
    private float kisde$antiCheatElytraSpeed(float original) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.antiCheatSpeed) {
            return Float.MAX_VALUE;
        }
        return original;
    }

    @Redirect(
            method = "processEntityAction(Lnet/minecraft/network/play/client/CPacketEntityAction;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;motionY:D", opcode = Opcodes.GETFIELD)
    )
    private double kisde$elytraCheckFix(EntityPlayerMP playerIn) {
        if (playerIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(playerIn.world)
                && SingleplayerCarpetSettings.elytraCheckFix) {
            return -1.0D;
        }
        return playerIn.motionY;
    }

    @Inject(
            method = "processClickWindow(Lnet/minecraft/network/play/client/CPacketClickWindow;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayerMP;isChangingQuantityOnly:Z", opcode = Opcodes.PUTFIELD, ordinal = 0)
    )
    private void kisde$itemDesynchFix(CPacketClickWindow packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.itemDesynchFix) {
            this.player.openContainer.detectAndSendChanges();
        }
    }
}
