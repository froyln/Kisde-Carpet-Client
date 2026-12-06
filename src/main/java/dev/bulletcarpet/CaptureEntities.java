package dev.bulletcarpet;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public final class CaptureEntities {
    private CaptureEntities() { }

    public static void validate(NBTTagList entities) {
        if (entities.tagCount() > 0 && entities.getTagType() != 10) throw new IllegalArgumentException("Invalid entity list");
        int[] count = {0};
        for (int i = 0; i < entities.tagCount(); i++) validate(entities.getCompoundTagAt(i), 0, count);
    }

    private static void validate(NBTTagCompound tag, int depth, int[] count) {
        if (depth >= 32 || ++count[0] > 4096) throw new IllegalArgumentException("Too many entities or passenger levels");
        if (!tag.hasKey("id", 8) || tag.getString("id").isEmpty() || !tag.hasKey("Pos", 9))
            throw new IllegalArgumentException("Missing entity type or position");
        NBTTagList pos = tag.getTagList("Pos", 6);
        if (pos.tagCount() != 3) throw new IllegalArgumentException("Invalid entity position");
        for (int i = 0; i < 3; i++) if (!Double.isFinite(pos.getDoubleAt(i))) throw new IllegalArgumentException("Invalid entity coordinate");
        if (tag.hasKey("Passengers")) {
            if (!tag.hasKey("Passengers", 9)) throw new IllegalArgumentException("Invalid passengers");
            NBTTagList passengers = (NBTTagList) tag.getTag("Passengers");
            if (passengers.tagCount() > 0 && passengers.getTagType() != 10) throw new IllegalArgumentException("Invalid passenger list");
            for (int i = 0; i < passengers.tagCount(); i++) validate(passengers.getCompoundTagAt(i), depth + 1, count);
        }
    }
}
