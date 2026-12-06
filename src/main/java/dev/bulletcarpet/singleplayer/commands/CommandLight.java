package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandLight extends CommandBase {
    @Override
    public String getName() {
        return "light";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/light [x y z] [relight]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandLight;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLight) {
            throw new CommandException("/light is disabled (/carpet commandLight true)");
        }
        BlockPos pos = args.length >= 3 ? parseBlockPos(sender, args, 0, false) : sender.getPosition();
        World world = sender.getEntityWorld();
        if ((args.length == 1 && "relight".equalsIgnoreCase(args[0]))
                || (args.length >= 4 && "relight".equalsIgnoreCase(args[3]))) {
            world.checkLight(pos);
        }
        int sky = world.getLightFor(EnumSkyBlock.SKY, pos);
        int block = world.getLightFor(EnumSkyBlock.BLOCK, pos);
        int combined = world.getLight(pos);
        sender.sendMessage(new TextComponentString(String.format(
                "Light at (%d, %d, %d): sky=%d, block=%d, combined=%d",
                pos.getX(), pos.getY(), pos.getZ(), sky, block, combined)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandLight) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return getTabCompletionCoordinate(args, 0, targetPos);
        }
        if (args.length == 4) {
            return getListOfStringsMatchingLastWord(args, "relight");
        }
        return Collections.emptyList();
    }
}
