package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandEnchant;
import net.minecraft.command.ICommandSender;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CommandEnchant.class)
public abstract class CommandEnchantMixin {
    @Redirect(
            method = "execute(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/command/ICommandSender;[Ljava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/Enchantment;getMaxLevel()I")
    )
    private int kisde$disableEnchantCommandCap(Enchantment enchantment, MinecraftServer server,
                                               ICommandSender sender, String[] args) {
        if (SingleplayerCarpetServer.isActiveFor(server) && SingleplayerCarpetSettings.disableEnchantmentCap) {
            return Short.MAX_VALUE;
        }
        return enchantment.getMaxLevel();
    }
}
