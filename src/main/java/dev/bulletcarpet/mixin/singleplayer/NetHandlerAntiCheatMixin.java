package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.CPacketClickWindow;
import net.minecraft.network.play.client.CPacketCreativeInventoryAction;
import net.minecraft.network.play.client.CPacketPlayerDigging;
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
            method = "processPlayerDigging(Lnet/minecraft/network/play/client/CPacketPlayerDigging;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$duplicationFixLogout(CPacketPlayerDigging packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.duplicationFixLogout
                && this.player.hasDisconnected()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "processClickWindow(Lnet/minecraft/network/play/client/CPacketClickWindow;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V", shift = At.Shift.AFTER)
    )
    private void kisde$beginWindowStacking(CPacketClickWindow packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
    }

    @Inject(method = "processClickWindow(Lnet/minecraft/network/play/client/CPacketClickWindow;)V", at = @At("RETURN"))
    private void kisde$endWindowStacking(CPacketClickWindow packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }

    @Inject(
            method = "processCreativeInventoryAction(Lnet/minecraft/network/play/client/CPacketCreativeInventoryAction;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V", shift = At.Shift.AFTER)
    )
    private void kisde$beginCreativeWindowStacking(CPacketCreativeInventoryAction packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
    }

    @Inject(method = "processCreativeInventoryAction(Lnet/minecraft/network/play/client/CPacketCreativeInventoryAction;)V", at = @At("RETURN"))
    private void kisde$endCreativeWindowStacking(CPacketCreativeInventoryAction packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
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
