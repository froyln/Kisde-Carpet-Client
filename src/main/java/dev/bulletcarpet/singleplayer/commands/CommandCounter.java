package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CommandCounter extends CommandBase {
    @Override
    public String getName() {
        return "counter";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/counter [color|reset] [reset|realtime]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return !"off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if ("off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)) {
            throw new CommandException("Hopper counters are disabled (/carpet hopperCounters wool)");
        }
        if (args.length == 0) {
            for (ITextComponent line : HopperCounter.formatAll(server, false)) {
                sender.sendMessage(line);
            }
            return;
        }
        if ("reset".equalsIgnoreCase(args[0])) {
            HopperCounter.resetAll(server);
            sender.sendMessage(new TextComponentString("Restarted all counters"));
            return;
        }
        if ("realtime".equalsIgnoreCase(args[0])) {
            for (ITextComponent line : HopperCounter.formatAll(server, true)) {
                sender.sendMessage(line);
            }
            return;
        }
        HopperCounter counter = HopperCounter.getCounter(args[0].toLowerCase(Locale.ENGLISH));
        if (counter == null) {
            throw new WrongUsageException("Unknown counter color: " + args[0]);
        }
        if (args.length == 1) {
            for (ITextComponent line : counter.format(server, false)) {
                sender.sendMessage(line);
            }
            return;
        }
        if ("reset".equalsIgnoreCase(args[1])) {
            counter.reset(server);
            sender.sendMessage(new TextComponentString("Restarted " + counter.name + " counter"));
            return;
        }
        if ("realtime".equalsIgnoreCase(args[1])) {
            for (ITextComponent line : counter.format(server, true)) {
                sender.sendMessage(line);
            }
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if ("off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> options = new ArrayList<>(HopperCounter.COUNTERS.keySet());
            options.add("reset");
            options.add("realtime");
            return getListOfStringsMatchingLastWord(args, options);
        }
        if (args.length == 2 && HopperCounter.getCounter(args[0].toLowerCase(Locale.ENGLISH)) != null) {
            return getListOfStringsMatchingLastWord(args, "reset", "realtime");
        }
        return Collections.emptyList();
    }
}
