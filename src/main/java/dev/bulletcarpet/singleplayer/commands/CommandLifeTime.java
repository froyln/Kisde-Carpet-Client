package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.LifeTimeTrackerHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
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
import java.util.Map;

public class CommandLifeTime extends AbstractCommand {
    @Override
    public String getName() {
        return "lifetime";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/lifetime [tracking <start|stop|restart>|<entity>]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandPermitted("commandLifeTime", sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!canUse(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        long tick = server.getTicks();
        if (args.length >= 1 && "tracking".equalsIgnoreCase(args[0])) {
            if (args.length != 2) {
                throw new IncorrectUsageException("/lifetime tracking <start|stop|restart>");
            }
            if ("start".equalsIgnoreCase(args[1]) || "restart".equalsIgnoreCase(args[1])) {
                LifeTimeTrackerHelper.start(tick);
                sender.sendMessage(new LiteralText("LifeTime tracking started."));
                return;
            }
            if ("stop".equalsIgnoreCase(args[1])) {
                LifeTimeTrackerHelper.stop();
                sender.sendMessage(new LiteralText("LifeTime tracking stopped."));
                return;
            }
            throw new IncorrectUsageException("/lifetime tracking <start|stop|restart>");
        }
        Map<String, LifeTimeTrackerHelper.EntityStats> stats = LifeTimeTrackerHelper.getStats();
        if (stats.isEmpty()) {
            sender.sendMessage(new LiteralText(
                    LifeTimeTrackerHelper.isTracking()
                            ? "No tracked entities recorded yet."
                            : "LifeTime tracking is not active. Run /lifetime tracking start"));
            return;
        }
        long elapsed = LifeTimeTrackerHelper.getElapsedTicks(tick);
        if (args.length == 1) {
            LifeTimeTrackerHelper.EntityStats s = stats.get(args[0].toLowerCase());
            if (s == null) {
                throw new CommandException("No stats recorded for entity: " + args[0]);
            }
            sendStatLine(sender, args[0].toLowerCase(), s, elapsed);
            return;
        }
        sender.sendMessage(new LiteralText(String.format(
                "LifeTime stats (%.1f min, tracking=%s):", elapsed / (20.0D * 60.0D), LifeTimeTrackerHelper.isTracking())));
        for (Map.Entry<String, LifeTimeTrackerHelper.EntityStats> entry : stats.entrySet()) {
            sendStatLine(sender, entry.getKey(), entry.getValue(), elapsed);
        }
    }

    private void sendStatLine(CommandSource sender, String name, LifeTimeTrackerHelper.EntityStats s, long elapsed) {
        double rate = s.spawned * (20.0D * 3600.0D) / elapsed;
        double avgLife = s.removed > 0 ? (double) s.totalLifeTicks / s.removed : 0.0D;
        long minLife = s.removed > 0 ? s.minLifeTicks : 0L;
        sender.sendMessage(new LiteralText(String.format(
                " - %s: spawned=%d (%.1f/h), removed=%d, life(min/avg/max)=%d/%.1f/%d gt",
                name, s.spawned, rate, s.removed, minLife, avgLife, s.maxLifeTicks)));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!canUse(server, sender)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> opts = new ArrayList<>();
            opts.add("tracking");
            opts.addAll(LifeTimeTrackerHelper.getStats().keySet());
            return suggestMatching(args, opts);
        }
        if (args.length == 2 && "tracking".equalsIgnoreCase(args[0])) {
            return suggestMatching(args, "start", "stop", "restart");
        }
        return Collections.emptyList();
    }
}
