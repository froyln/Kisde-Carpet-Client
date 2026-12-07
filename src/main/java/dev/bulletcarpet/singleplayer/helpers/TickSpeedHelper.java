package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public final class TickSpeedHelper {
    public static volatile float tickrate = 20.0F;
    public static volatile long mspt = 50L;
    public static volatile boolean isPaused = false;
    public static volatile boolean processEntities = true;
    private static volatile int tickStep = 0;
    private static volatile long warpTicksRemaining = 0L;
    private static volatile long warpTicksTotal = 0L;
    private static volatile long warpStartMillis = 0L;
    private static volatile ICommandSender warpSender = null;

    private TickSpeedHelper() {
    }

    public static void setTickRate(float rate) {
        if (rate < 0.01F) {
            rate = 0.01F;
        }
        tickrate = rate;
        mspt = Math.max(1L, Math.round(1000.0D / rate));
        CarpetClientConfigBridge.syncTickRate(tickrate);
    }

    public static boolean toggleFreeze() {
        isPaused = !isPaused;
        processEntities = !isPaused;
        tickStep = 0;
        return isPaused;
    }

    public static void setFreeze(boolean frozen) {
        isPaused = frozen;
        processEntities = !frozen;
        tickStep = 0;
    }

    public static void step(int ticks) {
        if (ticks <= 0) {
            return;
        }
        isPaused = true;
        tickStep = ticks;
        processEntities = true;
    }

    public static String startWarp(long ticks, ICommandSender sender) {
        if (ticks <= 0L) {
            if (warpTicksRemaining > 0L) {
                finishWarp(true);
                return "Tick warp interrupted.";
            }
            return "No tick warp in progress.";
        }
        if (warpTicksRemaining > 0L) {
            return "A tick warp is already running. Use /tick warp 0 to stop it.";
        }
        isPaused = false;
        processEntities = true;
        tickStep = 0;
        warpTicksTotal = ticks;
        warpTicksRemaining = ticks;
        warpStartMillis = System.currentTimeMillis();
        warpSender = sender;
        return String.format("Warping %d ticks...", ticks);
    }

    public static boolean isWarping() {
        return warpTicksRemaining > 0L;
    }

    public static long getWarpTicksRemaining() {
        return warpTicksRemaining;
    }

    public static long getTickIntervalMs(MinecraftServer server) {
        if (!SingleplayerCarpetServer.isActiveFor(server)) {
            return 50L;
        }
        if (warpTicksRemaining > 0L) {
            return 1L;
        }
        return mspt;
    }

    public static void onTickEnd() {
        if (tickStep > 0) {
            tickStep--;
            if (tickStep == 0) {
                processEntities = false;
            }
        }
        if (warpTicksRemaining > 0L) {
            warpTicksRemaining--;
            if (warpTicksRemaining == 0L) {
                finishWarp(false);
            }
        }
    }

    private static void finishWarp(boolean interrupted) {
        long completed = warpTicksTotal - warpTicksRemaining;
        long elapsedMs = Math.max(1L, System.currentTimeMillis() - warpStartMillis);
        double tps = completed * 1000.0D / elapsedMs;
        double avgMspt = (double) elapsedMs / Math.max(1L, completed);
        ICommandSender sender = warpSender;
        warpTicksRemaining = 0L;
        warpTicksTotal = 0L;
        warpSender = null;
        if (sender != null) {
            sender.sendMessage(new TextComponentString(String.format(
                    "%s %d ticks in %.2fs (%.1f TPS, %.2f mspt)",
                    interrupted ? "Tick warp interrupted after" : "Tick warp completed:",
                    completed, elapsedMs / 1000.0D, tps, avgMspt)));
        }
    }

    public static void reset() {
        tickrate = 20.0F;
        mspt = 50L;
        isPaused = false;
        processEntities = true;
        tickStep = 0;
        warpTicksRemaining = 0L;
        warpTicksTotal = 0L;
        warpStartMillis = 0L;
        warpSender = null;
    }
}
