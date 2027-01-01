package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.SummonCommand;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SummonCommand.class)
public abstract class CommandSummonLightningMixin {
    @Inject(
            method = "run(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/command/source/CommandSource;[Ljava/lang/String;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$summonNaturalLightning(MinecraftServer server, CommandSource sender, String[] args, CallbackInfo ci) {
        if (args.length >= 1
                && ("lightning_bolt".equalsIgnoreCase(args[0]) || "minecraft:lightning_bolt".equalsIgnoreCase(args[0]))
                && SingleplayerCarpetServer.isActiveFor(server)
                && SingleplayerCarpetSettings.summonNaturalLightning) {
            World world = sender.getCommandSourceWorld();
            Vec3d pos = sender.getCommandSourcePos();
            double x = pos.x;
            double y = pos.y;
            double z = pos.z;
            if (args.length >= 4) {
                try {
                    x = net.minecraft.server.command.AbstractCommand.parseTeleportCoordinate(x, args[1], true).getCoordinate();
                    y = net.minecraft.server.command.AbstractCommand.parseTeleportCoordinate(y, args[2], false).getCoordinate();
                    z = net.minecraft.server.command.AbstractCommand.parseTeleportCoordinate(z, args[3], true).getCoordinate();
                } catch (Exception ignored) {
                    return;
                }
            }
            world.addGlobalEntity(new LightningBoltEntity(world, x, y, z, false));
            sender.sendMessage(new TranslatableText("commands.summon.success"));
            ci.cancel();
        }
    }
}
