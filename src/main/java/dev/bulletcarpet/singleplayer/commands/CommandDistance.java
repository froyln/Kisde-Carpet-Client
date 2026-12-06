package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandDistance extends CommandBase {
    @Override
    public String getName() {
        return "distance";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/distance <x1> <y1> <z1> <x2> <y2> <z2>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandDistance;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandDistance) {
            throw new CommandException("/distance is disabled (/carpet commandDistance true)");
        }
        if (args.length != 6) {
            throw new WrongUsageException(getUsage(sender));
        }
        Vec3d origin = sender.getPositionVector();
        double x1 = parseCoordinate(origin.x, args[0], true).getResult();
        double y1 = parseCoordinate(origin.y, args[1], false).getResult();
        double z1 = parseCoordinate(origin.z, args[2], true).getResult();
        double x2 = parseCoordinate(origin.x, args[3], true).getResult();
        double y2 = parseCoordinate(origin.y, args[4], false).getResult();
        double z2 = parseCoordinate(origin.z, args[5], true).getResult();

        double dx = Math.abs(x2 - x1);
        double dy = Math.abs(y2 - y1);
        double dz = Math.abs(z2 - z1);
        double spherical = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double cylindrical = Math.sqrt(dx * dx + dz * dz);
        double manhattan = dx + dy + dz;

        sender.sendMessage(new TextComponentString(String.format(
                "Distance: %.2f (spherical), %.2f (cylindrical), %.2f (Manhattan)",
                spherical, cylindrical, manhattan)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandDistance) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return getTabCompletionCoordinate(args, 0, targetPos);
        }
        if (args.length >= 4 && args.length <= 6) {
            return getTabCompletionCoordinate(args, 3, targetPos);
        }
        return Collections.emptyList();
    }
}
