package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.CarpetMessenger;
import dev.bulletcarpet.singleplayer.rules.ParsedRule;
import dev.bulletcarpet.singleplayer.rules.RuleCategory;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CommandCarpet extends CommandBase {
    @Override
    public String getName() {
        return "carpet";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/carpet [list [category]|defaults|use <default|vanilla>|<rule> [value]|setDefault <rule> <value>|removeDefault <rule>]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender.canUseCommand(this.getRequiredPermissionLevel(), this.getName());
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!checkPermission(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        if (SingleplayerCarpetSettings.isLocked()) {
            listSettings(sender, "Carpet Mod admin locked with the following settings",
                    SingleplayerCarpetSettings.findNonDefault());
            return;
        }
        if (args.length == 0) {
            listSettings(sender, "Current Kisde-Carpet Settings", SingleplayerCarpetSettings.findNonDefault());
            sender.sendMessage(CarpetMessenger.text(SingleplayerCarpetSettings.VERSION, TextFormatting.GRAY, false, false));
            if (sender instanceof EntityPlayer) {
                sendCategories(sender);
            }
            return;
        }
        if ("list".equalsIgnoreCase(args[0])) {
            if (args.length == 1) {
                listSettings(sender, "All Kisde-Carpet Settings", SingleplayerCarpetSettings.getAllRules());
                sender.sendMessage(CarpetMessenger.text(SingleplayerCarpetSettings.VERSION, TextFormatting.GRAY, false, false));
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
                throw new WrongUsageException("/carpet use <default|vanilla>");
            }
            if ("default".equalsIgnoreCase(args[1])) {
                try {
                    SingleplayerCarpetSettings.loadFromConf(SingleplayerCarpetSettings.getActiveConfFile());
                    sender.sendMessage(CarpetMessenger.text("Reset settings to carpet.conf defaults.", TextFormatting.GREEN, false, false));
                } catch (IOException e) {
                    throw new CommandException("Could not reload carpet.conf: " + e.getMessage());
                }
                return;
            }
            if ("vanilla".equalsIgnoreCase(args[1])) {
                SingleplayerCarpetSettings.resetToVanilla();
                sender.sendMessage(CarpetMessenger.text("Reset all settings to vanilla defaults.", TextFormatting.GREEN, false, false));
                return;
            }
            throw new WrongUsageException("/carpet use <default|vanilla>");
        }
        if ("setDefault".equalsIgnoreCase(args[0])) {
            if (args.length != 3) {
                throw new WrongUsageException("/carpet setDefault <rule> <value>");
            }
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[1]);
            if (rule == null) {
                throw new WrongUsageException("Unknown setting: " + args[1]);
            }
            try {
                if (!SingleplayerCarpetSettings.setDefault(rule.name, args[2])) {
                    throw new WrongUsageException("Invalid value for " + rule.name + ": " + args[2]);
                }
            } catch (IOException e) {
                throw new CommandException("Could not save carpet.conf: " + e.getMessage());
            }
            sender.sendMessage(CarpetMessenger.text(
                    rule.name + " will default to: " + rule.getAsString(), TextFormatting.GREEN, false, false));
            return;
        }
        if ("removeDefault".equalsIgnoreCase(args[0])) {
            if (args.length != 2) {
                throw new WrongUsageException("/carpet removeDefault <rule>");
            }
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[1]);
            if (rule == null) {
                throw new WrongUsageException("Unknown setting: " + args[1]);
            }
            try {
                SingleplayerCarpetSettings.removeDefault(rule.name);
            } catch (IOException e) {
                throw new CommandException("Could not save carpet.conf: " + e.getMessage());
            }
            sender.sendMessage(CarpetMessenger.text(
                    rule.name + " will not be set upon restart", TextFormatting.GREEN, false, false));
            return;
        }

        ParsedRule rule = SingleplayerCarpetSettings.getRule(args[0]);
        if (rule == null) {
            throw new WrongUsageException("Unknown setting: " + args[0]);
        }
        if (args.length == 1) {
            sendRuleDetails(sender, rule);
            return;
        }
        if (args.length == 2) {
            if (!rule.set(args[1])) {
                throw new WrongUsageException("Invalid value for " + rule.name + ": " + args[1]);
            }
            ITextComponent msg = CarpetMessenger.text(rule.name + ": " + rule.getAsString() + ", ", TextFormatting.WHITE, false, false);
            msg.appendSibling(CarpetMessenger.clickable(
                    "[change permanently?]",
                    TextFormatting.AQUA,
                    false,
                    false,
                    "Click to save in carpet.conf across restarts",
                    ClickEvent.Action.SUGGEST_COMMAND,
                    "/carpet setDefault " + rule.name + " " + rule.getAsString()
            ));
            sender.sendMessage(msg);
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    private void listSettings(ICommandSender sender, String title, Collection<ParsedRule> rules) {
        sender.sendMessage(CarpetMessenger.text(title + ":", TextFormatting.WHITE, true, false));
        if (rules.isEmpty()) {
            sender.sendMessage(CarpetMessenger.text(" (none)", TextFormatting.GRAY, false, false));
            return;
        }
        for (ParsedRule rule : rules) {
            if (sender instanceof EntityPlayer) {
                sender.sendMessage(displayInteractiveRule(rule));
            } else {
                sender.sendMessage(new TextComponentString(" - " + rule.name + " = " + rule.getAsString()));
            }
        }
    }

    private ITextComponent displayInteractiveRule(ParsedRule rule) {
        String current = rule.getAsString();
        String def = rule.defaultAsString;
        ITextComponent line = CarpetMessenger.clickable(
                " - " + rule.name + " ",
                TextFormatting.WHITE,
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
            TextFormatting color = current.equalsIgnoreCase(def)
                    ? TextFormatting.GRAY
                    : (isDef ? TextFormatting.YELLOW : TextFormatting.GREEN);
            ClickEvent.Action action = isCurrent ? null : ClickEvent.Action.RUN_COMMAND;
            String cmd = isCurrent ? null : "/carpet " + rule.name + " " + option;
            String hover = isCurrent ? "current value" : "switch to " + option;
            line.appendSibling(CarpetMessenger.clickable(
                    "[" + option + "]",
                    color,
                    isDef,
                    isCurrent && !isDef,
                    hover,
                    action,
                    cmd
            ));
            if (i + 1 < rule.options.size()) {
                line.appendSibling(new TextComponentString(" "));
            }
        }
        return line;
    }

    private void sendCategories(ICommandSender sender) {
        ITextComponent line = CarpetMessenger.text("Browse Categories:\n", TextFormatting.WHITE, false, false);
        RuleCategory[] categories = RuleCategory.values();
        for (int i = 0; i < categories.length; i++) {
            String tag = categories[i].name().toLowerCase(Locale.ENGLISH);
            line.appendSibling(CarpetMessenger.clickable(
                    "[" + tag + "]",
                    TextFormatting.AQUA,
                    false,
                    false,
                    "list all " + tag + " settings",
                    ClickEvent.Action.RUN_COMMAND,
                    "/carpet list " + tag
            ));
            if (i + 1 < categories.length) {
                line.appendSibling(new TextComponentString(" "));
            }
        }
        sender.sendMessage(line);
    }

    private void sendRuleDetails(ICommandSender sender, ParsedRule rule) {
        sender.sendMessage(new TextComponentString(""));
        sender.sendMessage(CarpetMessenger.clickable(
                rule.name,
                TextFormatting.WHITE,
                true,
                false,
                "refresh",
                ClickEvent.Action.RUN_COMMAND,
                "/carpet " + rule.name
        ));
        sender.sendMessage(CarpetMessenger.text(rule.desc, TextFormatting.WHITE, false, false));
        for (String extra : rule.extra) {
            sender.sendMessage(CarpetMessenger.text(" " + extra, TextFormatting.GRAY, false, false));
        }
        ITextComponent tags = CarpetMessenger.text("Tags: ", TextFormatting.WHITE, false, false);
        for (int i = 0; i < rule.categories.size(); i++) {
            String tag = rule.categories.get(i).name().toLowerCase(Locale.ENGLISH);
            tags.appendSibling(CarpetMessenger.clickable(
                    "[" + tag + "]",
                    TextFormatting.AQUA,
                    false,
                    false,
                    "list all " + tag + " settings",
                    ClickEvent.Action.RUN_COMMAND,
                    "/carpet list " + tag
            ));
            if (i + 1 < rule.categories.size()) {
                tags.appendSibling(new TextComponentString(", "));
            }
        }
        sender.sendMessage(tags);

        String val = rule.getAsString();
        TextFormatting valColor = "true".equalsIgnoreCase(val) ? TextFormatting.GREEN : TextFormatting.DARK_RED;
        ITextComponent current = CarpetMessenger.text("Current value: ", TextFormatting.WHITE, false, false);
        current.appendSibling(CarpetMessenger.text(
                val + " (" + (rule.isDefault() ? "default" : "modified") + " value)",
                valColor,
                true,
                false
        ));
        sender.sendMessage(current);

        ITextComponent options = CarpetMessenger.text("Options: ", TextFormatting.WHITE, false, false);
        options.appendSibling(CarpetMessenger.text("[ ", TextFormatting.YELLOW, false, false));
        for (int i = 0; i < rule.options.size(); i++) {
            String opt = rule.options.get(i);
            boolean isDef = opt.equalsIgnoreCase(rule.defaultAsString);
            boolean isCur = opt.equalsIgnoreCase(val);
            options.appendSibling(CarpetMessenger.clickable(
                    opt,
                    isCur ? TextFormatting.GREEN : TextFormatting.YELLOW,
                    isCur,
                    isDef,
                    "switch to " + opt,
                    ClickEvent.Action.RUN_COMMAND,
                    "/carpet " + rule.name + " " + opt
            ));
            if (i + 1 < rule.options.size()) {
                options.appendSibling(CarpetMessenger.text(" ", TextFormatting.YELLOW, false, false));
            }
        }
        options.appendSibling(CarpetMessenger.text(" ]", TextFormatting.YELLOW, false, false));
        sender.sendMessage(options);
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (SingleplayerCarpetSettings.isLocked()) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> candidates = new ArrayList<>(Arrays.asList("list", "defaults", "use", "setDefault", "removeDefault"));
            for (ParsedRule rule : SingleplayerCarpetSettings.getAllRules()) {
                candidates.add(rule.name);
            }
            return getListOfStringsMatchingLastWord(args, candidates);
        }
        if (args.length == 2) {
            if ("list".equalsIgnoreCase(args[0])) {
                List<String> tags = new ArrayList<>();
                for (RuleCategory category : RuleCategory.values()) {
                    tags.add(category.name().toLowerCase(Locale.ENGLISH));
                }
                return getListOfStringsMatchingLastWord(args, tags);
            }
            if ("use".equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, "default", "vanilla");
            }
            if ("setDefault".equalsIgnoreCase(args[0]) || "removeDefault".equalsIgnoreCase(args[0])) {
                List<String> names = new ArrayList<>();
                for (ParsedRule rule : SingleplayerCarpetSettings.getAllRules()) {
                    names.add(rule.name);
                }
                return getListOfStringsMatchingLastWord(args, names);
            }
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[0]);
            if (rule != null) {
                return getListOfStringsMatchingLastWord(args, rule.options);
            }
        }
        if (args.length == 3 && "setDefault".equalsIgnoreCase(args[0])) {
            ParsedRule rule = SingleplayerCarpetSettings.getRule(args[1]);
            if (rule != null) {
                return getListOfStringsMatchingLastWord(args, rule.options);
            }
        }
        return Collections.emptyList();
    }
}
