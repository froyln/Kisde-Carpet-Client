package dev.bulletcarpet;

import java.io.*;
import java.nio.file.*;
import net.minecraft.Bootstrap;
import net.minecraft.nbt.*;

public final class SharedSchematicValidationCheck {
    private static final String PLACEMENT = "{\"origin\":[12,64,-30],\"rotation\":\"CLOCKWISE_90\",\"mirror\":\"LEFT_RIGHT\"}";
    private interface Action { void run() throws Exception; }
    private static void check(boolean valid, String message) { if (!valid) throw new AssertionError(message); }
    private static void rejected(Action action) throws Exception {
        try { action.run(); throw new AssertionError("Malformed shared data accepted"); }
        catch (IOException | IllegalArgumentException expected) {}
    }
    private static NbtCompound position(int x, int y, int z) {
        NbtCompound tag = new NbtCompound(); tag.putInt("x", x); tag.putInt("y", y); tag.putInt("z", z); return tag;
    }
    private static NbtCompound fixture(int sx, int sy, int sz) {
        NbtCompound file = new NbtCompound(), regions = new NbtCompound(), region = new NbtCompound();
        file.putInt("Version", 4); file.put("Metadata", new NbtCompound());
        region.put("Position", position(0, 0, 0)); region.put("Size", position(sx * 3, sy, sz));
        NbtList palette = new NbtList();
        for (String name : new String[] {"minecraft:stone", "minecraft:dirt", "minecraft:chest"}) { NbtCompound state = new NbtCompound(); state.putString("Name", name); palette.addElement(state); }
        region.put("BlockStatePalette", palette); region.put("BlockStates", new NbtLongArray(new long[] {36}));
        NbtList tiles = new NbtList(); NbtCompound tile = position(2, 0, 0); tile.putString("id", "minecraft:chest"); tiles.addElement(tile); region.put("TileEntities", tiles);
        regions.put("fixture", region); file.put("Regions", regions); return file;
    }
    private static void validate(NbtCompound data, String placement) throws Exception {
        Path file = Files.createTempFile("kisde-client-validation-", ".litematic");
        try {
            try (OutputStream output = Files.newOutputStream(file)) { NbtIo.writeCompressed(data, output); }
            SharedSchematicValidation.validate(file, placement);
        } finally { Files.deleteIfExists(file); }
    }
    private static void largeNbtArray() throws Exception {
        int length = 86_500_000 / Long.BYTES;
        Path file = Files.createTempFile("kisde-large-nbt-", ".litematic");
        try {
            try (DataOutputStream output = new DataOutputStream(new java.util.zip.GZIPOutputStream(Files.newOutputStream(file)))) {
                output.writeByte(10); output.writeUTF("");
                output.writeByte(12); output.writeUTF("BlockStates"); output.writeInt(length);
                byte[] zeros = new byte[8192];
                for (long remaining = (long) length * Long.BYTES; remaining > 0;) {
                    int count = (int) Math.min(remaining, zeros.length);
                    output.write(zeros, 0, count); remaining -= count;
                }
                output.writeByte(0);
            }
            NbtCompound tag = SharedSchematicValidation.readNbt(file, Long.MAX_VALUE);
            java.lang.reflect.Field data = java.util.Arrays.stream(NbtLongArray.class.getDeclaredFields())
                    .filter(field -> field.getType() == long[].class).findFirst().get();
            data.setAccessible(true);
            check(((long[]) data.get(tag.get("BlockStates"))).length == length, "Large NBT array did not load intact");
        } finally { Files.deleteIfExists(file); }
    }
    public static void main(String[] args) throws Exception {
        CaptureHeartbeatCheck.run();
        Bootstrap.init();
        for (int x : new int[] {-1, 1}) for (int y : new int[] {-1, 1}) for (int z : new int[] {-1, 1}) validate(fixture(x, y, z), PLACEMENT);
        NbtCompound bad = fixture(1, 1, 1); bad.getCompound("Regions").getCompound("fixture").put("BlockStates", new NbtLongArray(new long[0]));
        final NbtCompound shortStates = bad; rejected(() -> validate(shortStates, PLACEMENT));
        bad = fixture(1, 1, 1); bad.getCompound("Regions").getCompound("fixture").put("BlockStates", new NbtLongArray(new long[] {3}));
        final NbtCompound badIndex = bad; rejected(() -> validate(badIndex, PLACEMENT));
        bad = fixture(1, 1, 1); bad.getCompound("Regions").getCompound("fixture").getList("BlockStatePalette", 10).getCompound(0).putString("Name", "minecraft:does_not_exist");
        final NbtCompound unknown = bad; rejected(() -> validate(unknown, PLACEMENT));
        bad = fixture(1, 1, 1); NbtCompound region = bad.getCompound("Regions").getCompound("fixture"); region.getList("TileEntities", 10).getCompound(0).putInt("x", 3);
        final NbtCompound outsideTile = bad; rejected(() -> validate(outsideTile, PLACEMENT));
        bad = fixture(1, 1, 1); region = bad.getCompound("Regions").getCompound("fixture"); region.getList("TileEntities", 10).addElement(region.getList("TileEntities", 10).getCompound(0).copy());
        final NbtCompound duplicate = bad; rejected(() -> validate(duplicate, PLACEMENT));
        bad = fixture(1, 1, 1); region = bad.getCompound("Regions").getCompound("fixture"); region.put("Size", position(4096, 1, 4096));
        final NbtCompound chunks = bad; rejected(() -> validate(chunks, PLACEMENT));
        bad = fixture(1, 1, 1); region = bad.getCompound("Regions").getCompound("fixture"); region.put("Size", position(256, 256, 256)); region.put("BlockStates", new NbtLongArray(new long[524288]));
        bad.getCompound("Regions").put("second", fixture(1, 1, 1).getCompound("Regions").getCompound("fixture"));
        final NbtCompound aggregate = bad; rejected(() -> validate(aggregate, PLACEMENT));
        rejected(() -> SharedSchematicValidation.placement("{\"origin\":[0,256,0]}"));
        rejected(() -> SharedSchematicValidation.placement("{\"origin\":[0,64,0],\"rotation\":\"INVALID\"}"));
        rejected(() -> SharedSchematicValidation.placement("{\"origin\":[18446744073709551616,64,0]}"));
        check(!SharedSchematicValidation.placement("{\"origin\":[0,64,0],\"schematic\":\"../../untrusted\"}").contains("untrusted"), "Remote file path retained");
        rejected(() -> SharedSchematicValidation.arrayLength(-1));
        check(SharedSchematicValidation.arrayLength(Integer.MAX_VALUE) == Integer.MAX_VALUE, "Valid array length capped");
        check(SharedSchematicValidation.arrayLength(0) == 0, "Empty array rejected");
        for (int width : new int[] {1, 4, 8}) {
            int length = 86_500_000 / width;
            check(SharedSchematicValidation.arrayLength(length) == length, "86.5 MB NBT array rejected");
        }
        largeNbtArray();
        System.out.println("Shared signed regions, palette/packing/tile validation, aggregate bounds, placement sanitization and NBT array guards passed");
    }
}
