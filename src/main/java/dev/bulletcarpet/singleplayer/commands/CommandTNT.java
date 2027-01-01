package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CommandTNT extends AbstractCommand {
    @Override
    public String getName() {
        return "tnt";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/tnt [x y z [fuse]]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (args.length == 0) {
            sender.sendMessage(new LiteralText(String.format(
                    "TNT rules: fuse=%d, noBlockDamage=%s, noPrime=%s, doNotUpdate=%s, noMomentum=%s, angle=%.1f",
                    SingleplayerCarpetSettings.tntFuseLength,
                    SingleplayerCarpetSettings.explosionNoBlockDamage,
                    SingleplayerCarpetSettings.TNTdoesNotPrime,
                    SingleplayerCarpetSettings.TNTDoNotUpdate,
                    SingleplayerCarpetSettings.tntPrimerMomentumRemoved,
                    SingleplayerCarpetSettings.hardcodeTNTangle)));
            return;
        }
        World world = sender.getCommandSourceWorld();
        Vec3d origin = sender.getCommandSourcePos();
        double x = parseTeleportCoordinate(origin.x, args[0], true).getCoordinate();
        double y = args.length >= 2 ? parseTeleportCoordinate(origin.y, args[1], false).getCoordinate() : origin.y;
        double z = args.length >= 3 ? parseTeleportCoordinate(origin.z, args[2], true).getCoordinate() : origin.z;
        PrimedTntEntity tnt = new PrimedTntEntity(world, x, y, z, null);
        if (args.length >= 4) {
            tnt.setFuseTimer(parseInt(args[3], 0, 10000));
        }
        world.addEntity(tnt);
        sender.sendMessage(new LiteralText(String.format("Spawned primed TNT at (%.2f, %.2f, %.2f) fuse=%d", x, y, z, tnt.getFuse())));
    }
}
