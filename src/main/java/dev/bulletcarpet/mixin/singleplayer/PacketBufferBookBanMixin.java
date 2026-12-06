package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.network.PacketBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PacketBuffer.class)
public abstract class PacketBufferBookBanMixin {
    @Redirect(
            method = "readCompoundTag()Lnet/minecraft/nbt/NBTTagCompound;",
            at = @At(value = "NEW", target = "net/minecraft/nbt/NBTSizeTracker")
    )
    private NBTSizeTracker kisde$disableBookBan(long max) {
        if (SingleplayerCarpetServer.getActiveServer() != null && SingleplayerCarpetSettings.disableBookBan) {
            return NBTSizeTracker.INFINITE;
        }
        return new NBTSizeTracker(max);
    }
}
