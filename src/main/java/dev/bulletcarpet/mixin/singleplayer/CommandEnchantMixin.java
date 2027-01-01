package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.EnchantCommand;
import net.minecraft.server.command.source.CommandSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnchantCommand.class)
public abstract class CommandEnchantMixin {
    @Redirect(
            method = "run(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/command/source/CommandSource;[Ljava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/Enchantment;getMaxLevel()I")
    )
    private int kisde$disableEnchantCommandCap(Enchantment enchantment, MinecraftServer server,
                                               CommandSource sender, String[] args) {
        if (SingleplayerCarpetServer.isActiveFor(server) && SingleplayerCarpetSettings.disableEnchantmentCap) {
            return Short.MAX_VALUE;
        }
        return enchantment.getMaxLevel();
    }
}
