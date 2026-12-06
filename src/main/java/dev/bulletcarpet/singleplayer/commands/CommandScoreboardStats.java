package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.scoreboard.IScoreCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandScoreboardStats extends CommandBase {
    @Override
    public String getName() {
        return "sb";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/sb <criterion|clear>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.scoreboardStats;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.scoreboardStats) {
            throw new CommandException("/sb is disabled (/carpet scoreboardStats true)");
        }
        Scoreboard sb = server.getWorld(0).getScoreboard();
        if (args.length == 0 || "clear".equalsIgnoreCase(args[0])) {
            sb.setObjectiveInDisplaySlot(1, null);
            sender.sendMessage(new TextComponentString("Cleared sidebar scoreboard."));
            return;
        }
        String criterionName = args[0];
        IScoreCriteria criteria = IScoreCriteria.INSTANCES.get(criterionName);
        if (criteria == null) {
            throw new CommandException("Unknown scoreboard criterion: " + criterionName);
        }
        String objName = "sb." + Math.abs(criterionName.hashCode() % 100000);
        ScoreObjective obj = sb.getObjective(objName);
        if (obj == null) {
            obj = sb.addScoreObjective(objName, criteria);
            obj.setDisplayName(criterionName);
        }
        sb.setObjectiveInDisplaySlot(1, obj);
        sender.sendMessage(new TextComponentString("Displaying scoreboard stat: " + criterionName));
    }
}
