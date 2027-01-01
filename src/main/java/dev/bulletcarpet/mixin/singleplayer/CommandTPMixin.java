package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.TpCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TpCommand.class)
public abstract class CommandTPMixin extends AbstractCommand {
    @Inject(
            method = "run(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/command/source/CommandSource;[Ljava/lang/String;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$tpAcrossDimensions(MinecraftServer server, CommandSource sender, String[] args, CallbackInfo ci) throws CommandException {
        if (!SingleplayerCarpetServer.isActiveFor(server)
                || !SingleplayerCarpetSettings.tpAcrossDimensions
                || (args.length != 1 && args.length != 2)) {
            return;
        }
        Entity entity = args.length == 1 ? asPlayer(sender) : parseEntity(server, sender, args[0]);
        Entity target = parseEntity(server, sender, args[args.length - 1]);
        if (!(entity instanceof ServerPlayerEntity) || !(target instanceof ServerPlayerEntity) || entity.world == target.world) {
            return;
        }
        ServerPlayerEntity mover = (ServerPlayerEntity) entity;
        ServerPlayerEntity dest = (ServerPlayerEntity) target;
        SingleplayerMixinState.teleportPlayerAcrossDimensions(server, mover, dest);
        sendSuccess(sender, this, "commands.tp.success", mover.getName(), dest.getName());
        ci.cancel();
    }
}
