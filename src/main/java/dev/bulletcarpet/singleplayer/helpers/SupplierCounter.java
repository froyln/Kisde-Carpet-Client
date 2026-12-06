package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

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
        for (EnumDyeColor color : EnumDyeColor.values()) {
            counters.put(color.getName(), new HopperCounter(color, color.getName(), "scounter"));
        }
        COUNTERS = Collections.unmodifiableMap(counters);
    }

    private SupplierCounter() {
    }

    public static void add(MinecraftServer server, EnumDyeColor color, ItemStack stack) {
        if (!stack.isEmpty()) {
            HopperCounter counter = COUNTERS.get(color.getName());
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

    public static List<ITextComponent> formatAll(MinecraftServer server, boolean realTime) {
        List<ITextComponent> text = new ArrayList<>();
        for (HopperCounter counter : COUNTERS.values()) {
            if (counter.getTotalItems() > 0L) {
                text.addAll(counter.format(server, realTime));
            }
        }
        if (text.isEmpty()) {
            text.add(new TextComponentString("No items have been supplied yet."));
        }
        return text;
    }
}
