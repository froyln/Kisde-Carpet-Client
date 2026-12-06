package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.CarpetMessenger;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class HopperCounter {
    public static final HopperCounter CACTUS = new HopperCounter(EnumDyeColor.GREEN, "cactus", "counter");
    public static final HopperCounter ALL = new HopperCounter(EnumDyeColor.GRAY, "all", "counter");
    public static final Map<String, HopperCounter> COUNTERS;

    static {
        Map<String, HopperCounter> map = new LinkedHashMap<>();
        for (EnumDyeColor color : EnumDyeColor.values()) {
            map.put(color.getName(), new HopperCounter(color, color.getName(), "counter"));
        }
        map.put("cactus", CACTUS);
        map.put("all", ALL);
        COUNTERS = Collections.unmodifiableMap(map);
    }

    public static final class ItemKey {
        public final Item item;
        public final int metadata;
        public final String displayName;

        public ItemKey(ItemStack stack) {
            this.item = stack.getItem();
            this.metadata = stack.getMetadata();
            this.displayName = stack.getDisplayName();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ItemKey)) return false;
            ItemKey other = (ItemKey) o;
            return metadata == other.metadata && Objects.equals(item, other.item);
        }

        @Override
        public int hashCode() {
            return Objects.hash(item, metadata);
        }
    }

    public final EnumDyeColor color;
    public final String name;
    private final String command;
    private final Map<ItemKey, Long> counter = new LinkedHashMap<>();
    private long startTick;
    private long startMillis;

    public HopperCounter(EnumDyeColor color, String name, String command) {
        this.color = color;
        this.name = name;
        this.command = command;
    }

    public void add(MinecraftServer server, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (startTick == 0L) {
            startTick = server != null ? server.getTickCounter() : 1L;
            startMillis = MinecraftServer.getCurrentTimeMillis();
        }
        ItemKey key = new ItemKey(stack);
        Long existing = counter.get(key);
        counter.put(key, (existing == null ? 0L : existing) + stack.getCount());
    }

    public void reset(@Nullable MinecraftServer server) {
        counter.clear();
        startTick = server != null ? server.getTickCounter() : 0L;
        startMillis = MinecraftServer.getCurrentTimeMillis();
    }

    public void clear() {
        counter.clear();
        startTick = 0L;
        startMillis = 0L;
    }

    public long getTotalItems() {
        long sum = 0L;
        for (Long value : counter.values()) {
            sum += value;
        }
        return sum;
    }

    public List<ITextComponent> format(MinecraftServer server, boolean realTime) {
        if (counter.isEmpty()) {
            return Collections.singletonList(new TextComponentString(String.format("No items for %s yet", name)));
        }
        long total = getTotalItems();
        long ticks = Math.max(
                realTime ? (MinecraftServer.getCurrentTimeMillis() - startMillis) / 50L
                        : (server != null ? server.getTickCounter() - startTick : 1L),
                1L
        );
        if (total == 0L) {
            ITextComponent line = CarpetMessenger.text(
                    String.format("No items for %s yet (%.2f min.%s)",
                            name, ticks / (20.0 * 60.0), realTime ? " - real time" : ""),
                    TextFormatting.WHITE, false, false);
            line.appendSibling(CarpetMessenger.clickable(
                    " [X]", TextFormatting.DARK_RED, true, false,
                    "reset", ClickEvent.Action.RUN_COMMAND, "/" + command + " " + name + " reset"));
            return Collections.singletonList(line);
        }
        List<ITextComponent> lines = new ArrayList<>();
        ITextComponent header = CarpetMessenger.text(
                String.format("Counter: %s (%.2f min.%s)",
                        name, ticks / (20.0 * 60.0), realTime ? " - real time" : ""),
                TextFormatting.GOLD, true, false);
        header.appendSibling(CarpetMessenger.clickable(
                " [X]", TextFormatting.DARK_RED, true, false,
                "reset", ClickEvent.Action.RUN_COMMAND, "/" + command + " " + name + " reset"));
        lines.add(header);
        for (Map.Entry<ItemKey, Long> entry : counter.entrySet()) {
            long count = entry.getValue();
            lines.add(new TextComponentString(String.format(
                    " - %s: %d, %.1f/h",
                    entry.getKey().displayName,
                    count,
                    count * (20.0 * 60.0 * 60.0) / ticks)));
        }
        return lines;
    }

    @Nullable
    public static HopperCounter getCounter(String name) {
        return name == null ? null : COUNTERS.get(name);
    }

    public static void resetAll(@Nullable MinecraftServer server) {
        for (HopperCounter c : COUNTERS.values()) {
            c.reset(server);
        }
    }

    public static void clearAll() {
        for (HopperCounter c : COUNTERS.values()) {
            c.clear();
        }
    }

    public static List<ITextComponent> formatAll(MinecraftServer server, boolean realTime) {
        List<ITextComponent> text = new ArrayList<>();
        List<HopperCounter> sorted = new ArrayList<>(COUNTERS.values());
        sorted.sort(Comparator.comparingInt(c -> c.color.getMetadata()));
        for (HopperCounter c : sorted) {
            if (c.getTotalItems() > 0L) {
                text.addAll(c.format(server, realTime));
            }
        }
        if (text.isEmpty()) {
            text.add(new TextComponentString("No items have been counted yet."));
        }
        return text;
    }
}
