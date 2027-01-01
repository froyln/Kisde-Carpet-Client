package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.CarpetMessenger;
import dev.bulletcarpet.singleplayer.rules.ParsedRule;
import dev.bulletcarpet.singleplayer.rules.RuleCategory;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CommandCarpet extends AbstractCommand {
    @Override
    public String getName() {
        return "carpet";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/carpet [list [category]|defaults|use <default|vanilla>|<rule> [value]|setDefault <rule> <value>|removeDefault <rule>]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return sender.canUseCommand(this.getRequiredPermissionLevel(), this.getName());
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!canUse(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        if (SingleplayerCarpetSettings.isLocked()) {
            listSettings(sender, "Carpet Mod admin locked with the following settings",
                    SingleplayerCarpetSettings.findNonDefault());
            return;
        }
        if (args.length == 0) {
            listSettings(sender, "Current Kisde-Carpet Settings", SingleplayerCarpetSettings.findNonDefault());
            sender.sendMessage(CarpetMessenger.text(SingleplayerCarpetSettings.VERSION, Formatting.GRAY, false, false));
            if (sender instanceof PlayerEntity) {
                sendCategories(sender);
            }
            return;
        }
        if ("list".equalsIgnoreCase(args[0])) {
            if (args.length == 1) {
                listSettings(sender, "All Kisde-Carpet Settings", SingleplayerCarpetSettings.getAllRules());
                sender.sendMessage(CarpetMessenger.text(SingleplayerCarpetSettings.VERSION, Formatting.GRAY, false, false));
                return;
            }
            String tag = args[1].toLowerCase(Locale.ENGLISH);
            listSettings(sender, "Kisde-Carpet Settings matching \"" + tag + "\"",
                    SingleplayerCarpetSettings.findByCategory(tag));
            return;
        }
        if ("defaults".equalsIgnoreCase(args[0])) {
            try {
                listSettings(sender, "Current Startup Settings from carpet.conf",
                        SingleplayerCarpetSettings.findStartupOverrides());
            } catch (IOException e) {
                throw new CommandException("Could not read carpet.conf: " + e.getMessage());
            }
            return;
        }
        if ("use".equalsIgnoreCase(args[0])) {
            if (args.length != 2) {
                throw new IncorrectUsageException("/carpet use <default|vanilla>");
            }
            if ("default".equalsIgnoreCase(args[1])) {
                try {
                    SingleplayerCarpetSettings.loadFromConf(SingleplayerCarpetSettings.getActiveConfFile());
                    sender.sendMessage(CarpetMessenger.text("Reset settings to carpet.conf defaults.", Formatting.GREEN, false, false));
                } catch (IOException e) {
                    throw new CommandException("Could not reload carpet.conf: " + e.getMessage());
                }
                return;
            }
            if ("vanilla".equalsIgnoreCase(args[1])) {
                SingleplayerCarpetSettings.resetToVanilla();
                sender.sendMessage(CarpetMessenger.text("Reset all settings to vanilla defaults.", Formatting.GREEN, false, false));
                return;
            }
            throw new IncorrectUsageException("/carpet use <default|vanilla>");
        }
        if ("setDefault".equalsIgnoreCase(args[0])) {
            if (args.length != 3) {
                throw new IncorrectUsageException("/carpet setDefault <rule> <value>");
            }
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[1]);
            if (rule == null) {
                throw new IncorrectUsageException("Unknown setting: " + args[1]);
            }
            try {
                if (!SingleplayerCarpetSettings.setDefault(rule.name, args[2])) {
                    throw new IncorrectUsageException("Invalid value for " + rule.name + ": " + args[2]);
                }
            } catch (IOException e) {
                throw new CommandException("Could not save carpet.conf: " + e.getMessage());
            }
            sender.sendMessage(CarpetMessenger.text(
                    rule.name + " will default to: " + rule.getAsString(), Formatting.GREEN, false, false));
            return;
        }
        if ("removeDefault".equalsIgnoreCase(args[0])) {
            if (args.length != 2) {
                throw new IncorrectUsageException("/carpet removeDefault <rule>");
            }
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[1]);
            if (rule == null) {
                throw new IncorrectUsageException("Unknown setting: " + args[1]);
            }
            try {
                SingleplayerCarpetSettings.removeDefault(rule.name);
            } catch (IOException e) {
                throw new CommandException("Could not save carpet.conf: " + e.getMessage());
            }
            sender.sendMessage(CarpetMessenger.text(
                    rule.name + " will not be set upon restart", Formatting.GREEN, false, false));
            return;
        }

        ParsedRule rule = SingleplayerCarpetSettings.getRule(args[0]);
        if (rule == null) {
            throw new IncorrectUsageException("Unknown setting: " + args[0]);
        }
        if (args.length == 1) {
            sendRuleDetails(sender, rule);
            return;
        }
        if (args.length == 2) {
            if (!rule.set(args[1])) {
                throw new IncorrectUsageException("Invalid value for " + rule.name + ": " + args[1]);
            }
            Text msg = CarpetMessenger.text(rule.name + ": " + rule.getAsString() + ", ", Formatting.WHITE, false, false);
            msg.append(CarpetMessenger.clickable(
                    "[change permanently?]",
                    Formatting.AQUA,
                    false,
                    false,
                    "Click to save in carpet.conf across restarts",
                    ClickEvent.Action.SUGGEST_COMMAND,
                    "/carpet setDefault " + rule.name + " " + rule.getAsString()
            ));
            sender.sendMessage(msg);
            return;
        }
        throw new IncorrectUsageException(getUsage(sender));
    }

    private void listSettings(CommandSource sender, String title, Collection<ParsedRule> rules) {
        sender.sendMessage(CarpetMessenger.text(title + ":", Formatting.WHITE, true, false));
        if (rules.isEmpty()) {
            sender.sendMessage(CarpetMessenger.text(" (none)", Formatting.GRAY, false, false));
            return;
        }
        for (ParsedRule rule : rules) {
            if (sender instanceof PlayerEntity) {
                sender.sendMessage(displayInteractiveRule(rule));
            } else {
                sender.sendMessage(new LiteralText(" - " + rule.name + " = " + rule.getAsString()));
            }
        }
    }

    private Text displayInteractiveRule(ParsedRule rule) {
        String current = rule.getAsString();
        String def = rule.defaultAsString;
        Text line = CarpetMessenger.clickable(
                " - " + rule.name + " ",
                Formatting.WHITE,
                false,
                false,
                rule.desc,
                ClickEvent.Action.RUN_COMMAND,
                "/carpet " + rule.name
        );
        for (int i = 0; i < rule.options.size(); i++) {
            String option = rule.options.get(i);
            boolean isDef = option.equalsIgnoreCase(def);
            boolean isCurrent = option.equalsIgnoreCase(current);
            Formatting color = current.equalsIgnoreCase(def)
                    ? Formatting.GRAY
                    : (isDef ? Formatting.YELLOW : Formatting.GREEN);
            ClickEvent.Action action = isCurrent ? null : ClickEvent.Action.RUN_COMMAND;
            String cmd = isCurrent ? null : "/carpet " + rule.name + " " + option;
            String hover = isCurrent ? "current value" : "switch to " + option;
            line.append(CarpetMessenger.clickable(
                    "[" + option + "]",
                    color,
                    isDef,
                    isCurrent && !isDef,
                    hover,
                    action,
                    cmd
            ));
            if (i + 1 < rule.options.size()) {
                line.append(new LiteralText(" "));
            }
        }
        return line;
    }

    private void sendCategories(CommandSource sender) {
        Text line = CarpetMessenger.text("Browse Categories:\n", Formatting.WHITE, false, false);
        RuleCategory[] categories = RuleCategory.values();
        for (int i = 0; i < categories.length; i++) {
            String tag = categories[i].name().toLowerCase(Locale.ENGLISH);
            line.append(CarpetMessenger.clickable(
                    "[" + tag + "]",
                    Formatting.AQUA,
                    false,
                    false,
                    "list all " + tag + " settings",
                    ClickEvent.Action.RUN_COMMAND,
                    "/carpet list " + tag
            ));
            if (i + 1 < categories.length) {
                line.append(new LiteralText(" "));
            }
        }
        sender.sendMessage(line);
    }

    private void sendRuleDetails(CommandSource sender, ParsedRule rule) {
        sender.sendMessage(new LiteralText(""));
        sender.sendMessage(CarpetMessenger.clickable(
                rule.name,
                Formatting.WHITE,
                true,
                false,
                "refresh",
                ClickEvent.Action.RUN_COMMAND,
                "/carpet " + rule.name
        ));
        sender.sendMessage(CarpetMessenger.text(rule.desc, Formatting.WHITE, false, false));
        for (String extra : rule.extra) {
            sender.sendMessage(CarpetMessenger.text(" " + extra, Formatting.GRAY, false, false));
        }
        Text tags = CarpetMessenger.text("Tags: ", Formatting.WHITE, false, false);
        for (int i = 0; i < rule.categories.size(); i++) {
            String tag = rule.categories.get(i).name().toLowerCase(Locale.ENGLISH);
            tags.append(CarpetMessenger.clickable(
                    "[" + tag + "]",
                    Formatting.AQUA,
                    false,
                    false,
                    "list all " + tag + " settings",
                    ClickEvent.Action.RUN_COMMAND,
                    "/carpet list " + tag
            ));
            if (i + 1 < rule.categories.size()) {
                tags.append(new LiteralText(", "));
            }
        }
        sender.sendMessage(tags);

        String val = rule.getAsString();
        Formatting valColor = "true".equalsIgnoreCase(val) ? Formatting.GREEN : Formatting.DARK_RED;
        Text current = CarpetMessenger.text("Current value: ", Formatting.WHITE, false, false);
        current.append(CarpetMessenger.text(
                val + " (" + (rule.isDefault() ? "default" : "modified") + " value)",
                valColor,
                true,
                false
        ));
        sender.sendMessage(current);

        Text options = CarpetMessenger.text("Options: ", Formatting.WHITE, false, false);
        options.append(CarpetMessenger.text("[ ", Formatting.YELLOW, false, false));
        for (int i = 0; i < rule.options.size(); i++) {
            String opt = rule.options.get(i);
            boolean isDef = opt.equalsIgnoreCase(rule.defaultAsString);
            boolean isCur = opt.equalsIgnoreCase(val);
            options.append(CarpetMessenger.clickable(
                    opt,
                    isCur ? Formatting.GREEN : Formatting.YELLOW,
                    isCur,
                    isDef,
                    "switch to " + opt,
                    ClickEvent.Action.RUN_COMMAND,
                    "/carpet " + rule.name + " " + opt
            ));
            if (i + 1 < rule.options.size()) {
                options.append(CarpetMessenger.text(" ", Formatting.YELLOW, false, false));
            }
        }
        options.append(CarpetMessenger.text(" ]", Formatting.YELLOW, false, false));
        sender.sendMessage(options);
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (SingleplayerCarpetSettings.isLocked()) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> candidates = new ArrayList<>(Arrays.asList("list", "defaults", "use", "setDefault", "removeDefault"));
            for (ParsedRule rule : SingleplayerCarpetSettings.getAllRules()) {
                candidates.add(rule.name);
            }
            return suggestMatching(args, candidates);
        }
        if (args.length == 2) {
            if ("list".equalsIgnoreCase(args[0])) {
                List<String> tags = new ArrayList<>();
                for (RuleCategory category : RuleCategory.values()) {
                    tags.add(category.name().toLowerCase(Locale.ENGLISH));
                }
                return suggestMatching(args, tags);
            }
            if ("use".equalsIgnoreCase(args[0])) {
                return suggestMatching(args, "default", "vanilla");
            }
            if ("setDefault".equalsIgnoreCase(args[0]) || "removeDefault".equalsIgnoreCase(args[0])) {
                List<String> names = new ArrayList<>();
                for (ParsedRule rule : SingleplayerCarpetSettings.getAllRules()) {
                    names.add(rule.name);
                }
                return suggestMatching(args, names);
            }
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[0]);
            if (rule != null) {
                return suggestMatching(args, rule.options);
            }
        }
        if (args.length == 3 && "setDefault".equalsIgnoreCase(args[0])) {
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[1]);
            if (rule != null) {
                return suggestMatching(args, rule.options);
            }
        }
        return Collections.emptyList();
    }
}
