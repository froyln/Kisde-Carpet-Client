package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.nbt.NbtReadLimiter;
import net.minecraft.network.PacketByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PacketByteBuf.class)
public abstract class PacketBufferBookBanMixin {
    @Redirect(
            method = "readNbtCompound()Lnet/minecraft/nbt/NbtCompound;",
            at = @At(value = "NEW", target = "net/minecraft/nbt/NbtReadLimiter")
    )
    private NbtReadLimiter kisde$disableBookBan(long max) {
        if (SingleplayerCarpetServer.getActiveServer() != null && SingleplayerCarpetSettings.disableBookBan) {
            return NbtReadLimiter.UNLIMITED;
        }
        return new NbtReadLimiter(max);
    }
}
