package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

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
}
