package dev.bulletcarpet;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public final class CaptureEntities {
    private CaptureEntities() { }

    public static void validate(NbtList entities) {
        if (entities.size() > 0 && entities.getElementType() != 10) throw new IllegalArgumentException("Invalid entity list");
        int[] count = {0};
        for (int i = 0; i < entities.size(); i++) validate(entities.getCompound(i), 0, count);
    }

    private static void validate(NbtCompound tag, int depth, int[] count) {
        if (depth >= 32 || ++count[0] > 4096) throw new IllegalArgumentException("Too many entities or passenger levels");
        if (!tag.contains("id", 8) || tag.getString("id").isEmpty() || !tag.contains("Pos", 9))
            throw new IllegalArgumentException("Missing entity type or position");
        NbtList pos = tag.getList("Pos", 6);
        if (pos.size() != 3) throw new IllegalArgumentException("Invalid entity position");
        for (int i = 0; i < 3; i++) if (!Double.isFinite(pos.getDouble(i))) throw new IllegalArgumentException("Invalid entity coordinate");
        if (tag.contains("Passengers")) {
            if (!tag.contains("Passengers", 9)) throw new IllegalArgumentException("Invalid passengers");
            NbtList passengers = (NbtList) tag.get("Passengers");
            if (passengers.size() > 0 && passengers.getElementType() != 10) throw new IllegalArgumentException("Invalid passenger list");
            for (int i = 0; i < passengers.size(); i++) validate(passengers.getCompound(i), depth + 1, count);
        }
    }
}
