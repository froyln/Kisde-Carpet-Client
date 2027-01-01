package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CommandCounter extends AbstractCommand {
    @Override
    public String getName() {
        return "counter";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/counter [color|reset] [reset|realtime]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return !"off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if ("off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)) {
            throw new CommandException("Hopper counters are disabled (/carpet hopperCounters wool)");
        }
        if (args.length == 0) {
            for (Text line : HopperCounter.formatAll(server, false)) {
                sender.sendMessage(line);
            }
            return;
        }
        if ("reset".equalsIgnoreCase(args[0])) {
            HopperCounter.resetAll(server);
            sender.sendMessage(new LiteralText("Restarted all counters"));
            return;
        }
        if ("realtime".equalsIgnoreCase(args[0])) {
            for (Text line : HopperCounter.formatAll(server, true)) {
                sender.sendMessage(line);
            }
            return;
        }
        HopperCounter counter = HopperCounter.getCounter(args[0].toLowerCase(Locale.ENGLISH));
        if (counter == null) {
            throw new IncorrectUsageException("Unknown counter color: " + args[0]);
        }
        if (args.length == 1) {
            for (Text line : counter.format(server, false)) {
                sender.sendMessage(line);
            }
            return;
        }
        if ("reset".equalsIgnoreCase(args[1])) {
            counter.reset(server);
            sender.sendMessage(new LiteralText("Restarted " + counter.name + " counter"));
            return;
        }
        if ("realtime".equalsIgnoreCase(args[1])) {
            for (Text line : counter.format(server, true)) {
                sender.sendMessage(line);
            }
            return;
        }
        throw new IncorrectUsageException(getUsage(sender));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if ("off".equalsIgnoreCase(SingleplayerCarpetSettings.hopperCounters)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> options = new ArrayList<>(HopperCounter.COUNTERS.keySet());
            options.add("reset");
            options.add("realtime");
            return suggestMatching(args, options);
        }
        if (args.length == 2 && HopperCounter.getCounter(args[0].toLowerCase(Locale.ENGLISH)) != null) {
            return suggestMatching(args, "reset", "realtime");
        }
        return Collections.emptyList();
    }
}
