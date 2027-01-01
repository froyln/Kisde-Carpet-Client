package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandDistance extends AbstractCommand {
    @Override
    public String getName() {
        return "distance";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/distance <x1> <y1> <z1> <x2> <y2> <z2>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandDistance;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandDistance) {
            throw new CommandException("/distance is disabled (/carpet commandDistance true)");
        }
        if (args.length != 6) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        Vec3d origin = sender.getCommandSourcePos();
        double x1 = parseTeleportCoordinate(origin.x, args[0], true).getCoordinate();
        double y1 = parseTeleportCoordinate(origin.y, args[1], false).getCoordinate();
        double z1 = parseTeleportCoordinate(origin.z, args[2], true).getCoordinate();
        double x2 = parseTeleportCoordinate(origin.x, args[3], true).getCoordinate();
        double y2 = parseTeleportCoordinate(origin.y, args[4], false).getCoordinate();
        double z2 = parseTeleportCoordinate(origin.z, args[5], true).getCoordinate();

        double dx = Math.abs(x2 - x1);
        double dy = Math.abs(y2 - y1);
        double dz = Math.abs(z2 - z1);
        double spherical = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double cylindrical = Math.sqrt(dx * dx + dz * dz);
        double manhattan = dx + dy + dz;

        sender.sendMessage(new LiteralText(String.format(
                "Distance: %.2f (spherical), %.2f (cylindrical), %.2f (Manhattan)",
                spherical, cylindrical, manhattan)));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandDistance) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return suggestCoordinate(args, 0, targetPos);
        }
        if (args.length >= 4 && args.length <= 6) {
            return suggestCoordinate(args, 3, targetPos);
        }
        return Collections.emptyList();
    }
}
