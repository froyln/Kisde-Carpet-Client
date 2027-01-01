package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CommandStructure extends AbstractCommand {
    private static final List<String> STRUCTURES = Arrays.asList(
            "Stronghold", "Mansion", "Monument", "Village", "Mineshaft", "Temple", "Fortress", "EndCity"
    );

    @Override
    public String getName() {
        return "structure";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/structure <locate <name>|list>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandStructure;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandStructure) {
            throw new CommandException("/structure is disabled (/carpet commandStructure true)");
        }
        if (args.length == 0 || "list".equalsIgnoreCase(args[0])) {
            sender.sendMessage(new LiteralText("Structures: " + String.join(", ", STRUCTURES)));
            return;
        }
        String name = "locate".equalsIgnoreCase(args[0]) && args.length >= 2 ? args[1] : args[0];
        World world = sender.getCommandSourceWorld();
        BlockPos found = world.findNearestStructure(name, sender.getCommandSourceBlockPos(), false);
        if (found == null) {
            sender.sendMessage(new LiteralText("Could not locate structure: " + name));
        } else {
            sender.sendMessage(new LiteralText(String.format(
                    "Nearest %s at (%d, ~, %d)", name, found.getX(), found.getZ())));
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandStructure) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, "locate", "list");
        }
        if (args.length == 2 && "locate".equalsIgnoreCase(args[0])) {
            return suggestMatching(args, STRUCTURES);
        }
        return Collections.emptyList();
    }
}
