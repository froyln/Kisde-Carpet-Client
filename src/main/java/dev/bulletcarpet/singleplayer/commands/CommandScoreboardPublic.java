package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandScoreboardPublic extends AbstractCommand {
    @Override
    public String getName() {
        return "scoreboardPublic";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/scoreboardPublic <setdisplay <sidebar|list|belowName> [objective]|list>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandPublicScoreboard;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandPublicScoreboard) {
            throw new CommandException("/scoreboardPublic is disabled (/carpet commandPublicScoreboard true)");
        }
        Scoreboard sb = server.getWorld(0).getScoreboard();
        if (args.length == 0 || "list".equalsIgnoreCase(args[0])) {
            List<String> names = new ArrayList<>();
            for (ScoreboardObjective obj : sb.getObjectives()) {
                names.add(obj.getName());
            }
            sender.sendMessage(new LiteralText("Objectives: " + (names.isEmpty() ? "(none)" : String.join(", ", names))));
            return;
        }
        if ("setdisplay".equalsIgnoreCase(args[0]) && args.length >= 2) {
            int slot = Scoreboard.getDisplaySlot(args[1]);
            if (slot < 0) {
                throw new CommandException("Unknown display slot: " + args[1]);
            }
            ScoreboardObjective obj = args.length >= 3 ? sb.getObjective(args[2]) : null;
            sb.setDisplayObjective(slot, obj);
            sender.sendMessage(new LiteralText("Updated display slot " + args[1] + " to " + (obj == null ? "none" : obj.getName())));
            return;
        }
        throw new IncorrectUsageException(getUsage(sender));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandPublicScoreboard) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, "setdisplay", "list");
        }
        if (args.length == 2 && "setdisplay".equalsIgnoreCase(args[0])) {
            return suggestMatching(args, "sidebar", "list", "belowName");
        }
        if (args.length == 3 && "setdisplay".equalsIgnoreCase(args[0])) {
            List<String> names = new ArrayList<>();
            for (ScoreboardObjective obj : server.getWorld(0).getScoreboard().getObjectives()) {
                names.add(obj.getName());
            }
            return suggestMatching(args, names);
        }
        return Collections.emptyList();
    }
}
