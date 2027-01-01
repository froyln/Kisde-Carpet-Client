package dev.bulletcarpet.mixin;

import dev.bulletcarpet.ServerInventoryPreview;
import dev.bulletcarpet.LiteModBulletCarpet;
import dev.bulletcarpet.SharedSchematics;
import dev.bulletcarpet.AssistedPasteLifecycle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ServerInventoryPayloadMixin {
    @Inject(method = "handleCustomPayload", at = @At("HEAD"))
    private void bulletcarpet$receiveServerInventory(CustomPayloadS2CPacket packet, CallbackInfo ci) {
        if (!Minecraft.getInstance().isOnSameThread()) return;
        if ("REGISTER".equals(packet.getChannel()) || "UNREGISTER".equals(packet.getChannel())) {
            LiteModBulletCarpet.onServerChannels((ClientPlayNetworkHandler) (Object) this,
                    "REGISTER".equals(packet.getChannel()), packet.getData());
        } else if (dev.bulletcarpet.AnvilSync.CHANNEL.equals(packet.getChannel())) {
            dev.bulletcarpet.AnvilSync.receive(packet.getData());
        } else if (SharedSchematics.CHANNEL.equals(packet.getChannel())) {
            SharedSchematics.INSTANCE.receive(packet.getData());
        } else if (LiteModBulletCarpet.SCHEMATIC_RULES.equals(packet.getChannel())) {
            LiteModBulletCarpet.onSchematicRules(packet.getData());
        } else if ("pca:update_be".equals(packet.getChannel()) || "bc:inv_ack".equals(packet.getChannel())) {
            ServerInventoryPreview.instance().onCustomPayload(packet.getChannel(), packet.getData());
        } else if ("bc:paste_ack".equals(packet.getChannel())) {
            AssistedPasteLifecycle.onAck(packet.getData());
        }
    }

    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void bulletcarpet$registerChannels(net.minecraft.network.packet.s2c.play.LoginS2CPacket packet, CallbackInfo ci) {
        LiteModBulletCarpet.onJoin((ClientPlayNetworkHandler) (Object) this);
    }
}
