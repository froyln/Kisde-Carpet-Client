package dev.bulletcarpet;

import java.util.Locale;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;

public final class RidingEntitySummon {
    private RidingEntitySummon() { }

    public static String command(Entity entity) {
        Identifier id = Entities.getKey(entity);
        if (entity.isRiding() || id == null) return null;
        String command = String.format(Locale.ROOT, "/summon %s %f %f %f", id, entity.x, entity.y, entity.z);
        if (entity instanceof ItemFrameEntity) {
            BlockPos anchor = ((ItemFrameEntity) entity).getBlockPos();
            command = "/summon " + id + " " + anchor.getX() + " " + anchor.getY() + " " + anchor.getZ();
        }
        if (entity instanceof ItemFrameEntity || !entity.getPassengers().isEmpty()) {
            NbtCompound tree = tree(entity, 0, new int[] {0});
            tree.remove("id");
            command += " " + tree;
        }
        // shortcut: chat limits commands to 256 characters; larger entity payloads need typed entity paste.
        if (command.length() > 256) throw new IllegalArgumentException("Entity data exceeds the 256-character summon limit");
        return command;
    }

    private static NbtCompound tree(Entity entity, int depth, int[] count) {
        if (depth >= 32 || ++count[0] > 4096) throw new IllegalArgumentException("Too many entities or passenger levels");
        Identifier id = Entities.getKey(entity);
        if (id == null) throw new IllegalArgumentException("Unsupported passenger type");
        NbtCompound tag = new NbtCompound();
        tag.putString("id", id.toString());
        if (entity instanceof ItemFrameEntity) ((ItemFrameEntity) entity).writeCustomNbt(tag);
        if (!entity.getPassengers().isEmpty()) {
            NbtList passengers = new NbtList();
            for (Entity passenger : entity.getPassengers()) passengers.addElement(tree(passenger, depth + 1, count));
            tag.put("Passengers", passengers);
        }
        return tag;
    }
}
