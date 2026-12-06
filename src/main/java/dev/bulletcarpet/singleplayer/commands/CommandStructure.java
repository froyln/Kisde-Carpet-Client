package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CommandStructure extends CommandBase {
    private static final List<String> STRUCTURES = Arrays.asList(
            "Stronghold", "Mansion", "Monument", "Village", "Mineshaft", "Temple", "Fortress", "EndCity"
    );

    @Override
    public String getName() {
        return "structure";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/structure <locate <name>|list>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandStructure;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandStructure) {
            throw new CommandException("/structure is disabled (/carpet commandStructure true)");
        }
        if (args.length == 0 || "list".equalsIgnoreCase(args[0])) {
            sender.sendMessage(new TextComponentString("Structures: " + String.join(", ", STRUCTURES)));
            return;
        }
        String name = "locate".equalsIgnoreCase(args[0]) && args.length >= 2 ? args[1] : args[0];
        World world = sender.getEntityWorld();
        BlockPos found = world.findNearestStructure(name, sender.getPosition(), false);
        if (found == null) {
            sender.sendMessage(new TextComponentString("Could not locate structure: " + name));
        } else {
            sender.sendMessage(new TextComponentString(String.format(
                    "Nearest %s at (%d, ~, %d)", name, found.getX(), found.getZ())));
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandStructure) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "locate", "list");
        }
        if (args.length == 2 && "locate".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, STRUCTURES);
        }
        return Collections.emptyList();
    }
}
