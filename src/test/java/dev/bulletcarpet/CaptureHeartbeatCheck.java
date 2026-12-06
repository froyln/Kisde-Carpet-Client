package dev.bulletcarpet;

import dev.bulletcarpet.mixin.MultiplayerCreateSchematicTaskMixin;
import java.lang.reflect.Field;

public final class CaptureHeartbeatCheck {
    public static void run() throws Exception {
        MultiplayerCreateSchematicTaskMixin timer = new MultiplayerCreateSchematicTaskMixin() { };
        Field started = MultiplayerCreateSchematicTaskMixin.class.getDeclaredField("bulletcarpet$startedAt");
        started.setAccessible(true);
        started.setLong(timer, System.nanoTime() - 61_000_000_000L);
        timer.refreshCaptureTimeout();
        if (System.nanoTime() - started.getLong(timer) >= 60_000_000_000L)
            throw new AssertionError("Heartbeat did not reset timeout");
        System.out.println("PASS capture heartbeat resets inactivity timeout");
    }
}
