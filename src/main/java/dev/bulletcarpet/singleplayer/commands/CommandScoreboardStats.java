package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.StatHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.SyntaxErrorException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.item.Item;
import net.minecraft.scoreboard.IScoreCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CommandScoreboardStats extends CommandBase {
    @Override
    public String getName() {
        return "sb";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/sb <stat type(b|c|d|k|m|p|u|killedBy|or general stat)>.<target> [list|sidebar|belowName] OR /sb clear [sidebar|list|belowName|all]";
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
        if (args.length == 0 || args.length > 2) {
            throw new WrongUsageException(getUsage(sender));
        }

        Scoreboard scoreboard = server.getWorld(0).getScoreboard();
        if ("clear".equalsIgnoreCase(args[0])) {
            if (args.length == 2) {
                switch (args[1].toLowerCase(Locale.ROOT)) {
                    case "list":
                        checkAndDeleteScoreOnDisplay(0, scoreboard);
                        server.getPlayerList().sendMessage(new TextComponentString(TextFormatting.GRAY + "Tab cleared by " + sender.getName()));
                        break;
                    case "sidebar":
                        checkAndDeleteScoreOnDisplay(1, scoreboard);
                        server.getPlayerList().sendMessage(new TextComponentString(TextFormatting.GRAY + "Sidebar cleared by " + sender.getName()));
                        break;
                    case "belowname":
                        checkAndDeleteScoreOnDisplay(2, scoreboard);
                        server.getPlayerList().sendMessage(new TextComponentString(TextFormatting.GRAY + "belowName cleared by " + sender.getName()));
                        break;
                    case "all":
                        deleteAllScores(scoreboard);
                        server.getPlayerList().sendMessage(new TextComponentString(TextFormatting.GRAY + "Cleared all scores by " + sender.getName()));
                        break;
                    default:
                        throw new SyntaxErrorException("You can only clear list, sidebar, belowName or all");
                }
            } else {
                checkAndDeleteScoreOnDisplay(1, scoreboard);
                server.getPlayerList().sendMessage(new TextComponentString(TextFormatting.GRAY + "Sidebar cleared by " + sender.getName()));
            }
            return;
        }

        String[] arguments = args[0].split("\\.");
        IScoreCriteria scoreCriteria = null;
        String statType = "other";

        if (IScoreCriteria.INSTANCES.containsKey(args[0])) {
            scoreCriteria = IScoreCriteria.INSTANCES.get(args[0]);
            statType = "raw";
        } else {
            String criteria;
            switch (arguments[0]) {
                case "b":
                    if (arguments.length < 2) break;
                    criteria = "stat.breakItem.minecraft." + arguments[1] + (arguments.length == 3 ? "." + arguments[2] : "");
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = " broken";
                    break;
                case "c":
                    if (arguments.length < 2) break;
                    criteria = "stat.craftItem.minecraft." + arguments[1] + (arguments.length == 3 ? "." + arguments[2] : "");
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = " crafted";
                    break;
                case "d":
                    if (arguments.length < 2) break;
                    criteria = "stat.drop.minecraft." + arguments[1] + (arguments.length == 3 ? "." + arguments[2] : "");
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = " dropped";
                    break;
                case "k":
                    if (arguments.length < 2) break;
                    criteria = "stat.killEntity." + arguments[1];
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = " killed";
                    break;
                case "m":
                    if (arguments.length < 2) break;
                    criteria = "stat.mineBlock.minecraft." + arguments[1] + (arguments.length == 3 ? "." + arguments[2] : "");
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = " mined";
                    break;
                case "p":
                    if (arguments.length < 2) break;
                    criteria = "stat.pickup.minecraft." + arguments[1] + (arguments.length == 3 ? "." + arguments[2] : "");
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = " picked up";
                    break;
                case "u":
                    if (arguments.length < 2) break;
                    criteria = "stat.useItem.minecraft." + arguments[1] + (arguments.length == 3 ? "." + arguments[2] : "");
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = " used";
                    break;
                case "killedBy":
                    if (arguments.length < 2) break;
                    criteria = "stat.entityKilledBy." + arguments[1];
                    scoreCriteria = IScoreCriteria.INSTANCES.get(criteria);
                    statType = "Killed by ";
                    break;
                case "health":
                    scoreCriteria = IScoreCriteria.INSTANCES.get("health");
                    statType = "Health";
                    break;
                case "playedOneMinute":
                    scoreCriteria = IScoreCriteria.INSTANCES.get("stat.playOneMinute");
                    statType = "Minutes played";
                    break;
                default:
                    scoreCriteria = IScoreCriteria.INSTANCES.get("stat." + arguments[0]);
                    statType = "other";
                    break;
            }
        }

        if (scoreCriteria == null) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "That is not a valid stat"));
            return;
        }

        String objectiveName = "st." + args[0];
        if (!"raw".equals(statType) && arguments.length > 1) {
            Item item = Item.REGISTRY.getObject(new ResourceLocation(arguments[1]));
            int idForItem = Item.REGISTRY.getIDForObject(item);
            StringBuilder sb = new StringBuilder("st.").append(arguments[0]).append('.').append(idForItem);
            if (arguments.length > 2) {
                sb.append('.').append(arguments[2]);
            }
            objectiveName = sb.toString();
        }
        if (objectiveName.length() > 16) {
            objectiveName = objectiveName.substring(0, 16);
        }

        ScoreObjective objective = scoreboard.getObjective(objectiveName);
        if (objective == null) {
            objective = scoreboard.addScoreObjective(objectiveName, scoreCriteria);
            String displayName = buildDisplayName(args[0], arguments, statType);
            objective.setDisplayName(displayName);
        }

        if ("Minutes played".equals(statType)) {
            StatHelper.initializeWithDividerWithDifferentCriteria(
                    scoreboard, server, objective, 1200, IScoreCriteria.INSTANCES.get("stat.playOneMinute"));
        } else {
            StatHelper.initialize(scoreboard, server, objective);
        }

        int slot = 1;
        if (args.length == 2) {
            slot = Scoreboard.getObjectiveDisplaySlotNumber(args[1]);
            if (slot == -1) {
                throw new SyntaxErrorException("You can only display it on list, sidebar or belowName");
            }
        }
        ScoreObjective previous = scoreboard.getObjectiveInDisplaySlot(slot);
        scoreboard.setObjectiveInDisplaySlot(slot, objective);
        if (previous != null && previous != objective && !isObjectiveOnDisplay(previous, scoreboard)
                && previous.getName().startsWith("st.")) {
            scoreboard.removeObjective(previous);
        }
        String displaySlotName = Scoreboard.getObjectiveDisplaySlot(slot);
        server.getPlayerList().sendMessage(new TextComponentString(
                TextFormatting.GRAY + displaySlotName.substring(0, 1).toUpperCase(Locale.ROOT)
                        + displaySlotName.substring(1) + " changed by " + sender.getName()));
    }

    private static String buildDisplayName(String rawArg, String[] arguments, String statType) {
        String displayName;
        if ("Killed by ".equals(statType)) {
            displayName = TextFormatting.GOLD + statType + arguments[1];
        } else if ("Health".equals(statType) || "Minutes played".equals(statType)) {
            displayName = TextFormatting.GOLD + statType;
        } else if ("raw".equals(statType)) {
            displayName = TextFormatting.GOLD + rawArg;
        } else if ("other".equals(statType)) {
            displayName = TextFormatting.GOLD + arguments[0];
        } else {
            String base = arguments[1].replace('_', ' ');
            base = base.substring(0, 1).toUpperCase(Locale.ROOT) + base.substring(1);
            displayName = TextFormatting.GOLD + base + (arguments.length == 3 ? " " + arguments[2] : "") + statType;
        }
        displayName = abbreviate(displayName, "glazed", "glz");
        displayName = abbreviate(displayName, "terracotta", "terracota");
        displayName = abbreviate(displayName, "pressure", "prsure");
        displayName = abbreviate(displayName, "weighted", "wghtd");
        displayName = abbreviate(displayName, "crafted", "craft");
        displayName = abbreviate(displayName, "picked", "pick");
        displayName = abbreviate(displayName, "dropped", "drop");
        if (displayName.length() > 32) {
            displayName = displayName.substring(0, 32);
        }
        return displayName;
    }

    private static String abbreviate(String s, String from, String to) {
        return s.length() > 32 && s.contains(from) ? s.replace(from, to) : s;
    }

    private static boolean isObjectiveOnDisplay(ScoreObjective obj, Scoreboard scoreboard) {
        for (int i = 0; i <= 2; i++) {
            if (obj.equals(scoreboard.getObjectiveInDisplaySlot(i))) {
                return true;
            }
        }
        return false;
    }

    private static void deleteAllScores(Scoreboard scoreboard) {
        List<ScoreObjective> toRemove = new ArrayList<>();
        for (ScoreObjective obj : scoreboard.getScoreObjectives()) {
            if (obj.getName().startsWith("st.")) {
                toRemove.add(obj);
            }
        }
        for (ScoreObjective obj : toRemove) {
            scoreboard.removeObjective(obj);
        }
        for (int i = 0; i <= 2; i++) {
            scoreboard.setObjectiveInDisplaySlot(i, null);
        }
    }

    private static void checkAndDeleteScoreOnDisplay(int slot, Scoreboard scoreboard) throws CommandException {
        ScoreObjective current = scoreboard.getObjectiveInDisplaySlot(slot);
        if (current == null) {
            throw new SyntaxErrorException("There is no scoreboard to clear");
        }
        if (current.getName().startsWith("st.")) {
            scoreboard.removeObjective(current);
        } else {
            throw new CommandException("You can't clear a handmade scoreboard");
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.scoreboardStats) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> options = new ArrayList<>();
            options.add("clear");
            options.add("health");
            options.add("playedOneMinute");
            Set<String> keys = IScoreCriteria.INSTANCES.keySet();
            for (String key : keys) {
                String[] parts = key.split("\\.");
                if (parts.length >= 2 && "stat".equals(parts[0])) {
                    StringBuilder opt = new StringBuilder();
                    switch (parts[1]) {
                        case "breakItem": opt.append("b."); break;
                        case "craftItem": opt.append("c."); break;
                        case "drop": opt.append("d."); break;
                        case "killEntity": opt.append("k."); break;
                        case "mineBlock": opt.append("m."); break;
                        case "pickup": opt.append("p."); break;
                        case "useItem": opt.append("u."); break;
                        case "entityKilledBy": opt.append("killedBy."); break;
                        default: opt.append(parts[1]); break;
                    }
                    if (parts.length > 3) {
                        opt.append(parts[3]);
                        if (parts.length == 5) {
                            opt.append('.').append(parts[4]);
                        }
                    } else if (parts.length > 2) {
                        opt.append(parts[2]);
                    }
                    options.add(opt.toString());
                }
            }
            return getListOfStringsMatchingLastWord(args, options);
        }
        if (args.length == 2) {
            if ("clear".equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, "sidebar", "list", "belowName", "all");
            }
            return getListOfStringsMatchingLastWord(args, "sidebar", "list", "belowName");
        }
        return Collections.emptyList();
    }
}
