package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class NetHandlerAntiCheatMixin {
    @Shadow
    public ServerPlayerEntity player;

    @ModifyConstant(method = "handlePlayerMove", constant = @Constant(floatValue = 100.0F))
    private float kisde$antiCheatWalkSpeed(float original) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.antiCheatSpeed) {
            return Float.MAX_VALUE;
        }
        return original;
    }

    @ModifyConstant(method = "handlePlayerMove", constant = @Constant(floatValue = 300.0F))
    private float kisde$antiCheatElytraSpeed(float original) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.antiCheatSpeed) {
            return Float.MAX_VALUE;
        }
        return original;
    }

    @Redirect(
            method = "handlePlayerMovementAction(Lnet/minecraft/network/packet/c2s/play/PlayerMovementActionC2SPacket;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;velocityY:D", opcode = Opcodes.GETFIELD)
    )
    private double kisde$elytraCheckFix(ServerPlayerEntity playerIn) {
        if (playerIn != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(playerIn.world)
                && SingleplayerCarpetSettings.elytraCheckFix) {
            return -1.0D;
        }
        return playerIn.velocityY;
    }

    @Inject(
            method = "handlePlayerHandAction(Lnet/minecraft/network/packet/c2s/play/PlayerHandActionC2SPacket;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$duplicationFixLogout(PlayerHandActionC2SPacket packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.duplicationFixLogout
                && this.player.isDisconnected()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "handleInventoryMenuClickSlot(Lnet/minecraft/network/packet/c2s/play/InventoryMenuClickSlotC2SPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketUtils;ensureOnSameThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/handler/PacketHandler;Lnet/minecraft/util/BlockableEventLoop;)V", shift = At.Shift.AFTER)
    )
    private void kisde$beginWindowStacking(InventoryMenuClickSlotC2SPacket packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
    }

    @Inject(method = "handleInventoryMenuClickSlot(Lnet/minecraft/network/packet/c2s/play/InventoryMenuClickSlotC2SPacket;)V", at = @At("RETURN"))
    private void kisde$endWindowStacking(InventoryMenuClickSlotC2SPacket packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }

    @Inject(
            method = "handleCreativeMenuSlot(Lnet/minecraft/network/packet/c2s/play/CreativeMenuSlotC2SPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketUtils;ensureOnSameThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/handler/PacketHandler;Lnet/minecraft/util/BlockableEventLoop;)V", shift = At.Shift.AFTER)
    )
    private void kisde$beginCreativeWindowStacking(CreativeMenuSlotC2SPacket packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.beginPlayerInventoryStacking();
        }
    }

    @Inject(method = "handleCreativeMenuSlot(Lnet/minecraft/network/packet/c2s/play/CreativeMenuSlotC2SPacket;)V", at = @At("RETURN"))
    private void kisde$endCreativeWindowStacking(CreativeMenuSlotC2SPacket packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.stackableShulkersPlayerInventory) {
            SingleplayerMixinState.endPlayerInventoryStacking();
        }
    }

    @Inject(
            method = "handleInventoryMenuClickSlot(Lnet/minecraft/network/packet/c2s/play/InventoryMenuClickSlotC2SPacket;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/entity/living/player/ServerPlayerEntity;useItemCooldown:Z", opcode = Opcodes.PUTFIELD, ordinal = 0)
    )
    private void kisde$itemDesynchFix(InventoryMenuClickSlotC2SPacket packetIn, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.player.world)
                && SingleplayerCarpetSettings.itemDesynchFix) {
            this.player.menu.updateListeners();
        }
    }
}
