package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.StatHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Formatting;

public class CommandDigAll extends AbstractCommand {
    @Override
    public String getName() {
        return "dig-all";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/dig-all";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandDigAll;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!canUse(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        if (args.length != 0) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        Scoreboard scoreboard = server.getWorld(0).getScoreboard();
        ScoreboardObjective objective = scoreboard.getObjective("st.dig-all");
        if (objective != null && objective.getCriterion() != StatHelper.DIG_ALL) {
            throw new CommandException("Scoreboard st.dig-all already exists with a different criterion");
        }
        if (objective == null) {
            objective = scoreboard.createObjective("st.dig-all", StatHelper.DIG_ALL);
        }
        StatHelper.initialize(scoreboard, server, objective);
        objective.setDisplayName(Formatting.GOLD + "Dig-all");
        scoreboard.setDisplayObjective(1, objective);
    }
}
