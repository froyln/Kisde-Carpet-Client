package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class CommandTNT extends CommandBase {
    @Override
    public String getName() {
        return "tnt";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/tnt [x y z [fuse]]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            sender.sendMessage(new TextComponentString(String.format(
                    "TNT rules: fuse=%d, noBlockDamage=%s, noPrime=%s, doNotUpdate=%s, noMomentum=%s, angle=%.1f",
                    SingleplayerCarpetSettings.tntFuseLength,
                    SingleplayerCarpetSettings.explosionNoBlockDamage,
                    SingleplayerCarpetSettings.TNTdoesNotPrime,
                    SingleplayerCarpetSettings.TNTDoNotUpdate,
                    SingleplayerCarpetSettings.tntPrimerMomentumRemoved,
                    SingleplayerCarpetSettings.hardcodeTNTangle)));
            return;
        }
        World world = sender.getEntityWorld();
        Vec3d origin = sender.getPositionVector();
        double x = parseCoordinate(origin.x, args[0], true).getResult();
        double y = args.length >= 2 ? parseCoordinate(origin.y, args[1], false).getResult() : origin.y;
        double z = args.length >= 3 ? parseCoordinate(origin.z, args[2], true).getResult() : origin.z;
        EntityTNTPrimed tnt = new EntityTNTPrimed(world, x, y, z, null);
        if (args.length >= 4) {
            tnt.setFuse(parseInt(args[3], 0, 10000));
        }
        world.spawnEntity(tnt);
        sender.sendMessage(new TextComponentString(String.format("Spawned primed TNT at (%.2f, %.2f, %.2f) fuse=%d", x, y, z, tnt.getFuse())));
    }
}
