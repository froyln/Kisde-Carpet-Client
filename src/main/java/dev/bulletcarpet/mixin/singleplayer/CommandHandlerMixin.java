package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandHandler;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentTranslation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Mixin(CommandHandler.class)
public abstract class CommandHandlerMixin {
    private static final Set<String> BLOCKED_CHEAT_COMMANDS = new HashSet<>(
            Arrays.asList("gamemode", "tp", "teleport", "give", "setblock", "summon")
    );

    @Inject(method = "executeCommand(Lnet/minecraft/command/ICommandSender;Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void kisde$opPlayerNoCheat(ICommandSender sender, String rawCommand, CallbackInfoReturnable<Integer> cir) {
        if (!SingleplayerCarpetSettings.opPlayerNoCheat
                || !(sender.getCommandSenderEntity() instanceof EntityPlayerMP)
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
        if (BLOCKED_CHEAT_COMMANDS.contains(cmd) && sender.canUseCommand(2, cmd)) {
            sender.sendMessage(new TextComponentTranslation("commands.generic.permission"));
            cir.setReturnValue(0);
        }
    }
}
