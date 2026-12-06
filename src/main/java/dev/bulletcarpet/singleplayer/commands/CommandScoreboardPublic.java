package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandScoreboardPublic extends CommandBase {
    @Override
    public String getName() {
        return "scoreboardPublic";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/scoreboardPublic <setdisplay <sidebar|list|belowName> [objective]|list>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandPublicScoreboard;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandPublicScoreboard) {
            throw new CommandException("/scoreboardPublic is disabled (/carpet commandPublicScoreboard true)");
        }
        Scoreboard sb = server.getWorld(0).getScoreboard();
        if (args.length == 0 || "list".equalsIgnoreCase(args[0])) {
            List<String> names = new ArrayList<>();
            for (ScoreObjective obj : sb.getScoreObjectives()) {
                names.add(obj.getName());
            }
            sender.sendMessage(new TextComponentString("Objectives: " + (names.isEmpty() ? "(none)" : String.join(", ", names))));
            return;
        }
        if ("setdisplay".equalsIgnoreCase(args[0]) && args.length >= 2) {
            int slot = Scoreboard.getObjectiveDisplaySlotNumber(args[1]);
            if (slot < 0) {
                throw new CommandException("Unknown display slot: " + args[1]);
            }
            ScoreObjective obj = args.length >= 3 ? sb.getObjective(args[2]) : null;
            sb.setObjectiveInDisplaySlot(slot, obj);
            sender.sendMessage(new TextComponentString("Updated display slot " + args[1] + " to " + (obj == null ? "none" : obj.getName())));
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandPublicScoreboard) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "setdisplay", "list");
        }
        if (args.length == 2 && "setdisplay".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, "sidebar", "list", "belowName");
        }
        if (args.length == 3 && "setdisplay".equalsIgnoreCase(args[0])) {
            List<String> names = new ArrayList<>();
            for (ScoreObjective obj : server.getWorld(0).getScoreboard().getScoreObjectives()) {
                names.add(obj.getName());
            }
            return getListOfStringsMatchingLastWord(args, names);
        }
        return Collections.emptyList();
    }
}
