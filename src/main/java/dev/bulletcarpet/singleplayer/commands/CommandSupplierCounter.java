package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.helpers.SupplierCounter;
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

public class CommandSupplierCounter extends AbstractCommand {
    @Override
    public String getName() {
        return "scounter";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/scounter [color|reset] [reset|realtime]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.hopperNoItemCost;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.hopperNoItemCost) {
            throw new CommandException("Supplier counters require /carpet hopperNoItemCost true");
        }
        if (args.length == 0) {
            for (Text line : SupplierCounter.formatAll(server, false)) {
                sender.sendMessage(line);
            }
            return;
        }
        if ("reset".equalsIgnoreCase(args[0])) {
            SupplierCounter.resetAll(server);
            sender.sendMessage(new LiteralText("Restarted all supplier counters"));
            return;
        }
        if ("realtime".equalsIgnoreCase(args[0])) {
            for (Text line : SupplierCounter.formatAll(server, true)) {
                sender.sendMessage(line);
            }
            return;
        }
        HopperCounter counter = SupplierCounter.getCounter(args[0].toLowerCase(Locale.ENGLISH));
        if (counter == null) {
            throw new IncorrectUsageException("Unknown supplier counter color: " + args[0]);
        }
        if (args.length == 1) {
            for (Text line : counter.format(server, false)) {
                sender.sendMessage(line);
            }
            return;
        }
        if ("reset".equalsIgnoreCase(args[1])) {
            counter.reset(server);
            sender.sendMessage(new LiteralText("Restarted " + counter.name + " supplier counter"));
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
        if (!SingleplayerCarpetSettings.hopperNoItemCost) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> options = new ArrayList<>(SupplierCounter.COUNTERS.keySet());
            options.add("reset");
            options.add("realtime");
            return suggestMatching(args, options);
        }
        if (args.length == 2 && SupplierCounter.getCounter(args[0].toLowerCase(Locale.ENGLISH)) != null) {
            return suggestMatching(args, "reset", "realtime");
        }
        return Collections.emptyList();
    }
}
