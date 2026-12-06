package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandTP;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandTP.class)
public abstract class CommandTPMixin extends CommandBase {
    @Inject(
            method = "execute(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/command/ICommandSender;[Ljava/lang/String;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$tpAcrossDimensions(MinecraftServer server, ICommandSender sender, String[] args, CallbackInfo ci) throws CommandException {
        if (!SingleplayerCarpetServer.isActiveFor(server)
                || !SingleplayerCarpetSettings.tpAcrossDimensions
                || (args.length != 1 && args.length != 2)) {
            return;
        }
        Entity entity = args.length == 1 ? getCommandSenderAsPlayer(sender) : getEntity(server, sender, args[0]);
        Entity target = getEntity(server, sender, args[args.length - 1]);
        if (!(entity instanceof EntityPlayerMP) || !(target instanceof EntityPlayerMP) || entity.world == target.world) {
            return;
        }
        EntityPlayerMP mover = (EntityPlayerMP) entity;
        EntityPlayerMP dest = (EntityPlayerMP) target;
        SingleplayerMixinState.teleportPlayerAcrossDimensions(server, mover, dest);
        notifyCommandListener(sender, this, "commands.tp.success", mover.getName(), dest.getName());
        ci.cancel();
    }
}
