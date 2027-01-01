package dev.bulletcarpet;

import net.minecraft.nbt.*;

public final class CaptureEntitiesCheck {
    private static NbtCompound entity(String id) {
        NbtCompound tag = new NbtCompound();
        tag.putString("id", id);
        NbtList pos = new NbtList();
        pos.addElement(new NbtDouble(-0.5)); pos.addElement(new NbtDouble(-1)); pos.addElement(new NbtDouble(0.5));
        tag.put("Pos", pos);
        return tag;
    }
    private static void reject(NbtList list) {
        try { CaptureEntities.validate(list); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Invalid entities accepted");
    }
    private static void nbtRoundTrip(NbtList entities) throws Exception {
        NbtCompound region = new NbtCompound(); region.put("Entities", entities);
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        NbtIo.writeCompressed(region, bytes);
        NbtCompound saved = NbtIo.readCompressed(new java.io.ByteArrayInputStream(bytes.toByteArray()));
        assertRoundTrip(saved.getList("Entities", 10));
    }
    private static void assertRoundTrip(NbtList saved) {
        if (saved.size() != 1 || !"minecraft:minecart".equals(saved.getCompound(0).getString("id")) ||
                !"minecraft:pig".equals(saved.getCompound(0).getList("Passengers", 10).getCompound(0).getString("id")) ||
                saved.getCompound(0).getList("Pos", 6).getDouble(0) != -0.5)
            throw new AssertionError("Native schematic serialization lost entity, passenger or position");
    }
    public static void main(String[] args) throws Exception {
        NbtCompound cart = entity("minecraft:minecart"), pig = entity("minecraft:pig");
        NbtList list = new NbtList(), passengers = new NbtList();
        passengers.addElement(pig); cart.put("Passengers", passengers); list.addElement(cart);
        CaptureEntities.validate(list);
        nbtRoundTrip(list.copy());
        pig.remove("id"); reject(list); pig.putString("id", "minecraft:pig");
        NbtList badPos = new NbtList();
        for (int i = 0; i < 3; i++) badPos.addElement(new NbtDouble(Double.NaN));
        pig.put("Pos", badPos); reject(list);
        NbtList many = new NbtList();
        for (int i = 0; i < 4097; i++) many.addElement(entity("minecraft:pig"));
        reject(many);
        NbtCompound tree = entity("minecraft:minecart");
        list = new NbtList(); list.addElement(tree);
        for (int i = 0; i < 32; i++) {
            NbtList children = new NbtList(); NbtCompound child = entity("minecraft:pig");
            children.addElement(child); tree.put("Passengers", children); tree = child;
        }
        reject(list);
        System.out.println("PASS entity NBT round trip with pig passenger, validation, finite positions, entity count and depth limits");
    }
}
