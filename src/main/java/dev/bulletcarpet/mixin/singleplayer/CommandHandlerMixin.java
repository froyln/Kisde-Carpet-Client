package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;
import net.minecraft.server.command.handler.CommandRegistry;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

@Mixin(CommandRegistry.class)
public abstract class CommandHandlerMixin {
    @Inject(method = "run(Lnet/minecraft/server/command/source/CommandSource;Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void kisde$opPlayerNoCheat(CommandSource sender, String rawCommand, CallbackInfoReturnable<Integer> cir) {
        if (!SingleplayerCarpetSettings.opPlayerNoCheat
                || !(sender.asEntity() instanceof ServerPlayerEntity)
                || !SingleplayerCarpetServer.isActiveFor(sender.getServer())) {
            return;
        }
        String trimmed = rawCommand == null ? "" : rawCommand.trim();
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        String[] parts = trimmed.split("\\s+");
        if (parts.length == 0) {
            return;
        }
        String cmd = parts[0].toLowerCase(Locale.ENGLISH);
        if (SingleplayerMixinState.BLOCKED_CHEAT_COMMANDS.contains(cmd) && sender.canUseCommand(2, cmd)) {
            sender.sendMessage(new TranslatableText("commands.generic.permission"));
            cir.setReturnValue(0);
        }
    }
}
