package dev.bulletcarpet;

import net.minecraft.nbt.*;

public final class CaptureEntitiesCheck {
    private static NBTTagCompound entity(String id) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("id", id);
        NBTTagList pos = new NBTTagList();
        pos.appendTag(new NBTTagDouble(-0.5)); pos.appendTag(new NBTTagDouble(-1)); pos.appendTag(new NBTTagDouble(0.5));
        tag.setTag("Pos", pos);
        return tag;
    }
    private static void reject(NBTTagList list) {
        try { CaptureEntities.validate(list); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Invalid entities accepted");
    }
    private static void nbtRoundTrip(NBTTagList entities) throws Exception {
        NBTTagCompound region = new NBTTagCompound(); region.setTag("Entities", entities);
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        CompressedStreamTools.writeCompressed(region, bytes);
        NBTTagCompound saved = CompressedStreamTools.readCompressed(new java.io.ByteArrayInputStream(bytes.toByteArray()));
        assertRoundTrip(saved.getTagList("Entities", 10));
    }
    private static void assertRoundTrip(NBTTagList saved) {
        if (saved.tagCount() != 1 || !"minecraft:minecart".equals(saved.getCompoundTagAt(0).getString("id")) ||
                !"minecraft:pig".equals(saved.getCompoundTagAt(0).getTagList("Passengers", 10).getCompoundTagAt(0).getString("id")) ||
                saved.getCompoundTagAt(0).getTagList("Pos", 6).getDoubleAt(0) != -0.5)
            throw new AssertionError("Native schematic serialization lost entity, passenger or position");
    }
    public static void main(String[] args) throws Exception {
        NBTTagCompound cart = entity("minecraft:minecart"), pig = entity("minecraft:pig");
        NBTTagList list = new NBTTagList(), passengers = new NBTTagList();
        passengers.appendTag(pig); cart.setTag("Passengers", passengers); list.appendTag(cart);
        CaptureEntities.validate(list);
        nbtRoundTrip(list.copy());
        pig.removeTag("id"); reject(list); pig.setString("id", "minecraft:pig");
        NBTTagList badPos = new NBTTagList();
        for (int i = 0; i < 3; i++) badPos.appendTag(new NBTTagDouble(Double.NaN));
        pig.setTag("Pos", badPos); reject(list);
        NBTTagList many = new NBTTagList();
        for (int i = 0; i < 4097; i++) many.appendTag(entity("minecraft:pig"));
        reject(many);
        NBTTagCompound tree = entity("minecraft:minecart");
        list = new NBTTagList(); list.appendTag(tree);
        for (int i = 0; i < 32; i++) {
            NBTTagList children = new NBTTagList(); NBTTagCompound child = entity("minecraft:pig");
            children.appendTag(child); tree.setTag("Passengers", children); tree = child;
        }
        reject(list);
        System.out.println("PASS entity NBT round trip with pig passenger, validation, finite positions, entity count and depth limits");
    }
}
