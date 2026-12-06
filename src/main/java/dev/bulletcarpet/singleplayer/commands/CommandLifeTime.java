package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.LifeTimeTrackerHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CommandLifeTime extends CommandBase {
    @Override
    public String getName() {
        return "lifetime";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/lifetime [tracking <start|stop|restart>|<entity>]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandPermitted("commandLifeTime", sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!checkPermission(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        long tick = server.getTickCounter();
        if (args.length >= 1 && "tracking".equalsIgnoreCase(args[0])) {
            if (args.length != 2) {
                throw new WrongUsageException("/lifetime tracking <start|stop|restart>");
            }
            if ("start".equalsIgnoreCase(args[1]) || "restart".equalsIgnoreCase(args[1])) {
                LifeTimeTrackerHelper.start(tick);
                sender.sendMessage(new TextComponentString("LifeTime tracking started."));
                return;
            }
            if ("stop".equalsIgnoreCase(args[1])) {
                LifeTimeTrackerHelper.stop();
                sender.sendMessage(new TextComponentString("LifeTime tracking stopped."));
                return;
            }
            throw new WrongUsageException("/lifetime tracking <start|stop|restart>");
        }
        Map<String, LifeTimeTrackerHelper.EntityStats> stats = LifeTimeTrackerHelper.getStats();
        if (stats.isEmpty()) {
            sender.sendMessage(new TextComponentString(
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
        sender.sendMessage(new TextComponentString(String.format(
                "LifeTime stats (%.1f min, tracking=%s):", elapsed / (20.0D * 60.0D), LifeTimeTrackerHelper.isTracking())));
        for (Map.Entry<String, LifeTimeTrackerHelper.EntityStats> entry : stats.entrySet()) {
            sendStatLine(sender, entry.getKey(), entry.getValue(), elapsed);
        }
    }

    private void sendStatLine(ICommandSender sender, String name, LifeTimeTrackerHelper.EntityStats s, long elapsed) {
        double rate = s.spawned * (20.0D * 3600.0D) / elapsed;
        double avgLife = s.removed > 0 ? (double) s.totalLifeTicks / s.removed : 0.0D;
        long minLife = s.removed > 0 ? s.minLifeTicks : 0L;
        sender.sendMessage(new TextComponentString(String.format(
                " - %s: spawned=%d (%.1f/h), removed=%d, life(min/avg/max)=%d/%.1f/%d gt",
                name, s.spawned, rate, s.removed, minLife, avgLife, s.maxLifeTicks)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!checkPermission(server, sender)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> opts = new ArrayList<>();
            opts.add("tracking");
            opts.addAll(LifeTimeTrackerHelper.getStats().keySet());
            return getListOfStringsMatchingLastWord(args, opts);
        }
        if (args.length == 2 && "tracking".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, "start", "stop", "restart");
        }
        return Collections.emptyList();
    }
}
