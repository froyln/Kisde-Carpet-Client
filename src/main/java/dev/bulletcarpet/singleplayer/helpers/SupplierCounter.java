package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SupplierCounter {
    public static final Map<String, HopperCounter> COUNTERS;

    static {
        Map<String, HopperCounter> counters = new LinkedHashMap<>();
        for (DyeColor color : DyeColor.values()) {
            counters.put(color.serializeToString(), new HopperCounter(color, color.serializeToString(), "scounter"));
        }
        COUNTERS = Collections.unmodifiableMap(counters);
    }

    private SupplierCounter() {
    }

    public static void add(MinecraftServer server, DyeColor color, ItemStack stack) {
        if (!stack.isEmpty()) {
            HopperCounter counter = COUNTERS.get(color.serializeToString());
            if (counter != null) {
                counter.add(server, stack);
            }
        }
    }

    @Nullable
    public static HopperCounter getCounter(String name) {
        return name == null ? null : COUNTERS.get(name);
    }

    public static void resetAll(@Nullable MinecraftServer server) {
        for (HopperCounter counter : COUNTERS.values()) {
            counter.reset(server);
        }
    }

    public static void clearAll() {
        for (HopperCounter counter : COUNTERS.values()) {
            counter.clear();
        }
    }

    public static List<Text> formatAll(MinecraftServer server, boolean realTime) {
        List<Text> text = new ArrayList<>();
        for (HopperCounter counter : COUNTERS.values()) {
            if (counter.getTotalItems() > 0L) {
                text.addAll(counter.format(server, realTime));
            }
        }
        if (text.isEmpty()) {
            text.add(new LiteralText("No items have been supplied yet."));
        }
        return text;
    }
}
