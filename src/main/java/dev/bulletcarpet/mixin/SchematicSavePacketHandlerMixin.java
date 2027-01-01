package dev.bulletcarpet.mixin;

import io.netty.buffer.ByteBufInputStream;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtReadLimiter;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.Vec3i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import litematica.network.SchematicSavePacketHandler;
import litematica.schematic.ISchematicRegion;
import litematica.schematic.LitematicaSchematic;
import litematica.task.MultiplayerCreateSchematicTask;

@Mixin(value = SchematicSavePacketHandler.class, remap = false)
public abstract class SchematicSavePacketHandlerMixin {
    private static final long MAX_BLOCKS = 4000000; // matches the server capture block limit

    private static final int MAX_RESPONSE_BYTES = 16 * 1024 * 1024;
    private static final long MAX_CAPTURE_NBT_READ = 64L * 1024 * 1024;

    @Shadow(remap = false) @Final protected HashMap<UUID, MultiplayerCreateSchematicTask> pendingSaveTasks;
    @Shadow(remap = false) public abstract void removeSaveTask(UUID id);

    @Inject(method = "onPacketReceived", at = @At("HEAD"), cancellable = true, remap = false)
    private void bulletcarpet$validateBeforeNativeRead(PacketByteBuf packet, CallbackInfo ci) {
        if (this.pendingSaveTasks.isEmpty()) return;
        ci.cancel();
        NbtCompound data;
        try {
            if (packet.readableBytes() > MAX_RESPONSE_BYTES) throw new IOException("Response too large");
            data = NbtIo.read(new ByteBufInputStream(packet), new NbtReadLimiter(MAX_CAPTURE_NBT_READ));
            if (packet.isReadable()) throw new IOException("Trailing data");
        } catch (Exception e) {
            failAll("Rejected malformed server schematic data");
            return;
        }
        if (data == null) {
            failAll("Rejected empty server schematic data");
            return;
        }
        UUID id = readUuid(data);
        MultiplayerCreateSchematicTask task = id == null ? null : this.pendingSaveTasks.get(id);
        if (task == null) return;
        if (data.contains("Error", 8)) {
            fail(id, "Server schematic capture failed: " + data.getString("Error"));
            return;
        }
        if (data.contains("WaitingForChunks", 1) && data.getBoolean("WaitingForChunks") &&
                "AllAtOnce".equals(data.getString("SaveMethod")) && !data.contains("Regions")) {
            ((dev.bulletcarpet.CaptureHeartbeat) task).refreshCaptureTimeout();
            return;
        }
        try {
            validate(data, ((MultiplayerCreateSchematicTaskAccessor) task).bulletcarpet$getSchematic());
            task.getClass().getMethod("onReceiveData", NbtCompound.class).invoke(task, data);
            removeSaveTask(id);
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(id, "Rejected invalid server schematic data: " + e.getMessage());
        }
    }

    private void failAll(String message) {
        for (UUID id : new HashSet<>(this.pendingSaveTasks.keySet())) fail(id, message);
    }

    private void fail(UUID id, String message) {
        MultiplayerCreateSchematicTask task = this.pendingSaveTasks.get(id);
        removeSaveTask(id);
        if (task != null) task.stop();
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.sendMessage(new LiteralText("[Kisde-Carpet] " + message));
        }
    }

    private static void validate(NbtCompound data, LitematicaSchematic schematic) {
        if (!"AllAtOnce".equals(data.getString("SaveMethod")) || !data.contains("SaveMethod", 8)) throw new IllegalArgumentException("unsupported save method");
        if (!data.contains("Regions", 10)) throw new IllegalArgumentException("missing regions");
        NbtCompound regions = data.getCompound("Regions");
        Set<String> expected = new HashSet<>(schematic.getRegionNames());
        if (expected.isEmpty() || expected.size() > 32 || !expected.equals(regions.getKeys())) throw new IllegalArgumentException("region set mismatch");
        for (String name : expected) {
            if (!regions.contains(name, 10)) throw new IllegalArgumentException("invalid region " + name);
            NbtCompound region = regions.getCompound(name);
            ISchematicRegion selected = schematic.getSchematicRegion(name);
            validateRegion(name, region, selected);
        }
    }

    private static void validateRegion(String name, NbtCompound region, ISchematicRegion expected) {
        if (!region.contains("Blocks", 10) || !region.contains("BlockEntities", 9)) throw new IllegalArgumentException("missing blocks or block entities");
        NbtCompound blocks = region.getCompound("Blocks");
        if (!blocks.contains("sizeX", 3) || !blocks.contains("sizeY", 3) || !blocks.contains("sizeZ", 3)) throw new IllegalArgumentException("missing dimensions");
        int sizeX = blocks.getInt("sizeX"), sizeY = blocks.getInt("sizeY"), sizeZ = blocks.getInt("sizeZ");
        Vec3i expectedSize = expectedSize(expected);
        int expectedX = Math.abs(expectedSize.getX()), expectedY = Math.abs(expectedSize.getY()), expectedZ = Math.abs(expectedSize.getZ());
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0 || sizeX != expectedX || sizeY != expectedY || sizeZ != expectedZ) throw new IllegalArgumentException(name + " dimensions differ: expected " + expectedX + "x" + expectedY + "x" + expectedZ + ", received " + sizeX + "x" + sizeY + "x" + sizeZ);
        long volume = Math.multiplyExact(Math.multiplyExact((long) sizeX, sizeY), sizeZ);
        if (volume > MAX_BLOCKS) throw new IllegalArgumentException("region exceeds block limit");
        if (!blocks.contains("BlockStatePalette", 9) || !blocks.contains("BlockStates", 12)) throw new IllegalArgumentException("missing block data");
        NbtList palette = blocks.getList("BlockStatePalette", 10);
        if (palette.size() == 0 || palette.size() > volume) throw new IllegalArgumentException("invalid palette size");
        for (int i = 0; i < palette.size(); i++) dev.bulletcarpet.SharedSchematicValidation.validateState(palette.getCompound(i));
        int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
        long bitCount = Math.multiplyExact(volume, bits);
        long[] words = ((NBTTagLongArrayAccessor) blocks.get("BlockStates")).bulletcarpet$getData();
        if (words.length != (bitCount + 63) / 64) throw new IllegalArgumentException("packed state length mismatch");
        long mask = (1L << bits) - 1L;
        for (long i = 0; i < volume; i++) {
            long bitIndex = i * bits;
            int word = (int) (bitIndex >>> 6), offset = (int) (bitIndex & 63);
            long state = words[word] >>> offset;
            if (offset + bits > 64) state |= words[word + 1] << (64 - offset);
            if ((state & mask) >= palette.size()) throw new IllegalArgumentException("palette index out of range");
        }
        if (region.contains("Entities")) {
            if (!region.contains("Entities", 9)) throw new IllegalArgumentException("invalid entities");
            dev.bulletcarpet.CaptureEntities.validate((NbtList) region.get("Entities"));
        }
        NbtList tiles = region.getList("BlockEntities", 10);
        if (tiles.size() > volume) throw new IllegalArgumentException("too many block entities");
        Set<Long> positions = new HashSet<>();
        for (int i = 0; i < tiles.size(); i++) {
            NbtCompound tile = tiles.getCompound(i);
            if (!tile.contains("x", 3) || !tile.contains("y", 3) || !tile.contains("z", 3) || !tile.contains("id", 8)) throw new IllegalArgumentException("invalid block entity");
            int x = tile.getInt("x"), y = tile.getInt("y"), z = tile.getInt("z");
            if (x < 0 || y < 0 || z < 0 || x >= sizeX || y >= sizeY || z >= sizeZ) throw new IllegalArgumentException("block entity outside region");
            long key = ((long) y * sizeZ + z) * sizeX + x;
            if (!positions.add(key)) throw new IllegalArgumentException("duplicate block entity position");
        }
    }

    private static UUID readUuid(NbtCompound data) {
        if (!data.contains("UUIDM", 4) || !data.contains("UUIDL", 4)) return null;
        return new UUID(data.getLong("UUIDM"), data.getLong("UUIDL"));
    }

    private static Vec3i expectedSize(ISchematicRegion region) {
        try {
            return (Vec3i) region.getClass().getMethod("getSize").invoke(region);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Unable to inspect selected region dimensions", e);
        }
    }
}
