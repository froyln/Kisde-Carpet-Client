package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.CarpetMessenger;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class HopperCounter {
    public static final HopperCounter CACTUS = new HopperCounter(DyeColor.GREEN, "cactus", "counter");
    public static final HopperCounter ALL = new HopperCounter(DyeColor.GRAY, "all", "counter");
    public static final Map<String, HopperCounter> COUNTERS;

    static {
        Map<String, HopperCounter> map = new LinkedHashMap<>();
        for (DyeColor color : DyeColor.values()) {
            map.put(color.serializeToString(), new HopperCounter(color, color.serializeToString(), "counter"));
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
            this.displayName = stack.getHoverName();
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

    public final DyeColor color;
    public final String name;
    private final String command;
    private final Map<ItemKey, Long> counter = new LinkedHashMap<>();
    private long startTick;
    private long startMillis;

    public HopperCounter(DyeColor color, String name, String command) {
        this.color = color;
        this.name = name;
        this.command = command;
    }

    public void add(MinecraftServer server, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (startTick == 0L) {
            startTick = server != null ? server.getTicks() : 1L;
            startMillis = MinecraftServer.getTimeMillis();
        }
        ItemKey key = new ItemKey(stack);
        Long existing = counter.get(key);
        counter.put(key, (existing == null ? 0L : existing) + stack.getSize());
    }

    public void reset(@Nullable MinecraftServer server) {
        counter.clear();
        startTick = server != null ? server.getTicks() : 0L;
        startMillis = MinecraftServer.getTimeMillis();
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

    public List<Text> format(MinecraftServer server, boolean realTime) {
        if (counter.isEmpty()) {
            return Collections.singletonList(new LiteralText(String.format("No items for %s yet", name)));
        }
        long total = getTotalItems();
        long ticks = Math.max(
                realTime ? (MinecraftServer.getTimeMillis() - startMillis) / 50L
                        : (server != null ? server.getTicks() - startTick : 1L),
                1L
        );
        if (total == 0L) {
            Text line = CarpetMessenger.text(
                    String.format("No items for %s yet (%.2f min.%s)",
                            name, ticks / (20.0 * 60.0), realTime ? " - real time" : ""),
                    Formatting.WHITE, false, false);
            line.append(CarpetMessenger.clickable(
                    " [X]", Formatting.DARK_RED, true, false,
                    "reset", ClickEvent.Action.RUN_COMMAND, "/" + command + " " + name + " reset"));
            return Collections.singletonList(line);
        }
        List<Text> lines = new ArrayList<>();
        Text header = CarpetMessenger.text(
                String.format("Counter: %s (%.2f min.%s)",
                        name, ticks / (20.0 * 60.0), realTime ? " - real time" : ""),
                Formatting.GOLD, true, false);
        header.append(CarpetMessenger.clickable(
                " [X]", Formatting.DARK_RED, true, false,
                "reset", ClickEvent.Action.RUN_COMMAND, "/" + command + " " + name + " reset"));
        lines.add(header);
        for (Map.Entry<ItemKey, Long> entry : counter.entrySet()) {
            long count = entry.getValue();
            lines.add(new LiteralText(String.format(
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

    public static List<Text> formatAll(MinecraftServer server, boolean realTime) {
        List<Text> text = new ArrayList<>();
        List<HopperCounter> sorted = new ArrayList<>(COUNTERS.values());
        sorted.sort(Comparator.comparingInt(c -> c.color.getId()));
        for (HopperCounter c : sorted) {
            if (c.getTotalItems() > 0L) {
                text.addAll(c.format(server, realTime));
            }
        }
        if (text.isEmpty()) {
            text.add(new LiteralText("No items have been counted yet."));
        }
        return text;
    }
}
