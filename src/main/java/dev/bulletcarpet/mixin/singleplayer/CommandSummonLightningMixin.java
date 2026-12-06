package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandSummon;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandSummon.class)
public abstract class CommandSummonLightningMixin {
    @Inject(
            method = "execute(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/command/ICommandSender;[Ljava/lang/String;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$summonNaturalLightning(MinecraftServer server, ICommandSender sender, String[] args, CallbackInfo ci) {
        if (args.length >= 1
                && ("lightning_bolt".equalsIgnoreCase(args[0]) || "minecraft:lightning_bolt".equalsIgnoreCase(args[0]))
                && SingleplayerCarpetServer.isActiveFor(server)
                && SingleplayerCarpetSettings.summonNaturalLightning) {
            World world = sender.getEntityWorld();
            Vec3d pos = sender.getPositionVector();
            double x = pos.x;
            double y = pos.y;
            double z = pos.z;
            if (args.length >= 4) {
                try {
                    x = net.minecraft.command.CommandBase.parseCoordinate(x, args[1], true).getResult();
                    y = net.minecraft.command.CommandBase.parseCoordinate(y, args[2], false).getResult();
                    z = net.minecraft.command.CommandBase.parseCoordinate(z, args[3], true).getResult();
                } catch (Exception ignored) {
                    return;
                }
            }
            world.addWeatherEffect(new EntityLightningBolt(world, x, y, z, false));
            sender.sendMessage(new TextComponentTranslation("commands.summon.success"));
            ci.cancel();
        }
    }
}
