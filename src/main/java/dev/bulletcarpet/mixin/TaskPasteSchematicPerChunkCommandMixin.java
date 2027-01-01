package dev.bulletcarpet.mixin;

import dev.bulletcarpet.LiteModBulletCarpet;
import dev.bulletcarpet.AssistedPasteLifecycle;
import dev.bulletcarpet.AssistedPasteTask;
import dev.bulletcarpet.SchematicWorldAccess;
import io.netty.buffer.Unpooled;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.atomic.AtomicLong;
import litematica.scheduler.tasks.TaskPasteSchematicPerChunkCommand;
import litematica.world.WorldSchematic;
import malilib.util.position.IntBoundingBox;

@Mixin(value = TaskPasteSchematicPerChunkCommand.class, remap = false)
public abstract class TaskPasteSchematicPerChunkCommandMixin implements AssistedPasteTask {
    @Unique private static final int MAX_REQUEST_BYTES = 1048576; // must match the server paste reassembly cap
    @Unique private static final AtomicLong BULLET_CARPET_OPERATION_IDS = new AtomicLong(System.currentTimeMillis() * 1000L);
    @Unique private long bulletcarpet$operation;
    @Unique private int bulletcarpet$sequence;
    @Unique private boolean bulletcarpet$operationClosed;
    @Unique private final java.util.Set<java.util.UUID> bulletcarpet$summonedRoots = new java.util.HashSet<>();

    @Shadow @Final private int maxCommandsPerTick;
    @Shadow private int sentCommandsThisTick;
    @Shadow private int sentCommandsTotal;
    @Shadow private int currentX;
    @Shadow private int currentY;
    @Shadow private int currentZ;
    @Shadow private int currentIndex;
    @Shadow private int boxVolume;
    @Shadow private boolean boxInProgress;
    @Shadow private void summonEntities(IntBoundingBox box, WorldSchematic schematic, LocalClientPlayerEntity sender) {
        throw new AssertionError();
    }

    @Inject(method = "processBox", at = @At("HEAD"), cancellable = true)
    private void bulletcarpet$pasteServerBlockEntities(ChunkPos chunk, IntBoundingBox box, WorldSchematic schematic, ClientWorld clientWorld, LocalClientPlayerEntity sender, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (!LiteModBulletCarpet.isAssistedPasteEnabled() || mc.isSingleplayer() || mc.player == null) return;
        if (!this.boxInProgress) {
            if (this.bulletcarpet$operation == 0) {
                this.bulletcarpet$operation = BULLET_CARPET_OPERATION_IDS.incrementAndGet();
                AssistedPasteLifecycle.register((TaskPasteSchematicPerChunkCommand) (Object) this, this.bulletcarpet$operation);
            }
            this.currentX = box.minX;
            this.currentY = box.minY;
            this.currentZ = box.minZ;
            this.boxVolume = (box.maxX - box.minX + 1) * (box.maxY - box.minY + 1) * (box.maxZ - box.minZ + 1);
            this.currentIndex = 0;
            this.boxInProgress = true;
        }
        BlockPos.Mutable pos = new BlockPos.Mutable();
        while (this.currentIndex < this.boxVolume) {
            pos.set(this.currentX, this.currentY, this.currentZ);
            this.advance(box);
            BlockState source = SchematicWorldAccess.getBlockState(schematic, pos);
            BlockState destination = clientWorld.getBlockState(pos);
            if (source.getMaterial() == Material.AIR && destination.getMaterial() == Material.AIR) continue;
            BlockState state = source.getBlock().getStateFromMetadata(source.getBlock().getMetadataFromState(source));
            TaskPasteSchematicPerChunkBaseAccessor task = (TaskPasteSchematicPerChunkBaseAccessor) this;
            if (task.bulletcarpet$getChangedBlockOnly() && destination == state &&
                    SchematicWorldAccess.getTileEntity(schematic, pos) == null) continue;
            if (task.bulletcarpet$getReplaceBehavior() == litematica.util.value.ReplaceBehavior.NONE && destination.getMaterial() != Material.AIR) continue;
            if (task.bulletcarpet$getReplaceBehavior() == litematica.util.value.ReplaceBehavior.WITH_NON_AIR && source.getMaterial() == Material.AIR) continue;
            try {
                this.sendBlock(mc.player, schematic, pos, state);
                this.sentCommandsThisTick++;
                this.sentCommandsTotal++;
            } catch (Exception e) {
                mc.player.sendMessage(new net.minecraft.text.LiteralText("[Kisde-Carpet] Assisted paste stopped: " + e.getMessage()));
                ((TaskPasteSchematicPerChunkCommand) (Object) this).stop();
                cir.setReturnValue(true);
                return;
            }
            if (this.sentCommandsThisTick >= this.maxCommandsPerTick) {
                cir.setReturnValue(false);
                return;
            }
        }
        this.summonEntities(box, schematic, sender);
        this.boxInProgress = false;
        cir.setReturnValue(true);
    }

    @Inject(method = "summonEntities", at = @At("HEAD"), cancellable = true, remap = false)
    private void bulletcarpet$keepRidingGroups(IntBoundingBox box, WorldSchematic schematic, LocalClientPlayerEntity sender, CallbackInfo ci) {
        if (!LiteModBulletCarpet.isAssistedPasteEnabled() || Minecraft.getInstance().isSingleplayer()) return;
        ci.cancel();
        try {
            net.minecraft.util.math.Box bounds = new net.minecraft.util.math.Box(
                    box.minX, box.minY, box.minZ, box.maxX + 1.0, box.maxY + 1.0, box.maxZ + 1.0);
            for (net.minecraft.entity.Entity entity : SchematicWorldAccess.getEntities(schematic, bounds)) {
                if (this.bulletcarpet$summonedRoots.contains(entity.getUuid())) continue;
                String command = dev.bulletcarpet.RidingEntitySummon.command(entity);
                if (command != null) {
                    sender.sendChat(command);
                    this.bulletcarpet$summonedRoots.add(entity.getUuid());
                }
            }
        } catch (IllegalArgumentException e) {
            sender.sendMessage(new net.minecraft.text.LiteralText("[Kisde-Carpet] Entity paste stopped: " + e.getMessage()));
            ((TaskPasteSchematicPerChunkCommand) (Object) this).stop();
        }
    }

    @Inject(method = "execute", at = @At("RETURN"), remap = false)
    private void bulletcarpet$completeOperation(CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue()) && this.bulletcarpet$operation != 0 && !this.bulletcarpet$operationClosed) {
            if (this.bulletcarpet$sequence == 0) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) mc.player.sendMessage(new net.minecraft.text.LiteralText("[Kisde-Carpet] No blocks matched the paste replacement and layer settings (0 updates)."));
            } else {
                this.sendControl("Complete");
            }
            this.bulletcarpet$operationClosed = true;
        }
    }

    @Inject(method = "stop", at = @At("HEAD"), remap = false)
    private void bulletcarpet$cancelOperation(CallbackInfo ci) {
        if (this.bulletcarpet$operation != 0 && !this.bulletcarpet$operationClosed) {
            if (this.bulletcarpet$sequence != 0) this.sendControl("Cancel");
            this.bulletcarpet$operationClosed = true;
        }
        AssistedPasteLifecycle.clear(this.bulletcarpet$operation);
    }

    @Override
    @Unique
    public void bulletcarpet$markOperationClosed() {
        this.bulletcarpet$operationClosed = true;
    }

    private void advance(IntBoundingBox box) {
        this.currentY++;
        if (this.currentY > box.maxY) {
            this.currentY = box.minY;
            this.currentX++;
            if (this.currentX > box.maxX) {
                this.currentX = box.minX;
                this.currentZ++;
            }
        }
        this.currentIndex++;
    }

    private void sendBlock(LocalClientPlayerEntity player, WorldSchematic world, BlockPos pos, BlockState state) throws Exception {
        NbtCompound request = new NbtCompound();
        request.putInt("x", pos.getX());
        request.putInt("y", pos.getY());
        request.putInt("z", pos.getZ());
        request.putLong("Operation", this.bulletcarpet$operation);
        request.putInt("Sequence", this.bulletcarpet$sequence);
        request.putInt("Dimension", player.dimension);
        request.put("BlockState", writeState(state));
        BlockEntity tile = SchematicWorldAccess.getTileEntity(world, pos);
        if (tile != null) {
            NbtCompound tag = tile.writeNbt(new NbtCompound());
            if (!LiteModBulletCarpet.canPasteInventories()) {
                tag.remove("Items");
                tag.remove("LootTable");
                tag.remove("LootTableSeed");
            }
            request.put("BlockEntity", tag);
        }
        PacketByteBuf data = new PacketByteBuf(Unpooled.buffer());
        try {
            data.writeNbtCompound(request);
            if (data.writerIndex() > MAX_REQUEST_BYTES) throw new IllegalArgumentException("block data exceeds the plugin packet limit");
            sendSplit(player, data);
            this.bulletcarpet$sequence++;
        } finally {
            if (data.refCnt() > 0) data.release();
        }
    }

    @Unique
    private void sendControl(String action) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.networkHandler == null) return;
        NbtCompound request = new NbtCompound();
        request.putString("Action", action);
        request.putLong("Operation", this.bulletcarpet$operation);
        request.putInt("Sequence", this.bulletcarpet$sequence);
        PacketByteBuf data = new PacketByteBuf(Unpooled.buffer());
        try {
            data.writeNbtCompound(request);
            sendSplit(mc.player, data);
        } catch (RuntimeException ignored) {
            if (data.refCnt() > 0) data.release();
        }
    }

    private static void sendSplit(LocalClientPlayerEntity player, PacketByteBuf data) {
        int length = data.writerIndex();
        data.resetReaderIndex();
        for (int offset = 0; offset < length; offset += 32762) {
            int slice = Math.min(length - offset, 32762);
            PacketByteBuf fragment = new PacketByteBuf(Unpooled.buffer(slice + 5));
            if (offset == 0) fragment.writeVarInt(length);
            fragment.writeBytes(data, slice);
            player.networkHandler.sendPacket(new CustomPayloadC2SPacket("bulletcarpet:paste", fragment));
        }
    }

    private static NbtCompound writeState(BlockState state) {
        Identifier name = Block.REGISTRY.getKey(state.getBlock());
        if (name == null) throw new IllegalArgumentException("block has no registry name");
        NbtCompound tag = new NbtCompound();
        tag.putString("Name", name.toString());
        if (!state.values().isEmpty()) {
            NbtCompound properties = new NbtCompound();
            for (Property<?> property : state.values().keySet()) properties.putString(property.getName(), propertyValue(state, property));
            tag.put("Properties", properties);
        }
        return tag;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static String propertyValue(BlockState state, Property property) {
        return property.getName(state.get(property));
    }
}
