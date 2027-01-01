package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandLight extends AbstractCommand {
    @Override
    public String getName() {
        return "light";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/light [x y z] [relight]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandLight;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLight) {
            throw new CommandException("/light is disabled (/carpet commandLight true)");
        }
        BlockPos pos = args.length >= 3 ? parseBlockPos(sender, args, 0, false) : sender.getCommandSourceBlockPos();
        World world = sender.getCommandSourceWorld();
        if ((args.length == 1 && "relight".equalsIgnoreCase(args[0]))
                || (args.length >= 4 && "relight".equalsIgnoreCase(args[3]))) {
            world.checkLight(pos);
        }
        int sky = world.getLight(LightType.SKY, pos);
        int block = world.getLight(LightType.BLOCK, pos);
        int combined = world.getActualLight(pos);
        sender.sendMessage(new LiteralText(String.format(
                "Light at (%d, %d, %d): sky=%d, block=%d, combined=%d",
                pos.getX(), pos.getY(), pos.getZ(), sky, block, combined)));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandLight) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return suggestCoordinate(args, 0, targetPos);
        }
        if (args.length == 4) {
            return suggestMatching(args, "relight");
        }
        return Collections.emptyList();
    }
}
