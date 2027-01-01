package dev.bulletcarpet;

import litematica.scheduler.tasks.TaskPasteSchematicPerChunkCommand;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.LiteralText;

public final class AssistedPasteLifecycle {
    private static TaskPasteSchematicPerChunkCommand task;
    private static long operation;
    private static long rejectedOperation;

    private AssistedPasteLifecycle() {
    }

    public static void register(TaskPasteSchematicPerChunkCommand currentTask, long currentOperation) {
        task = currentTask;
        operation = currentOperation;
    }

    public static void clear(long completedOperation) {
        if (operation == completedOperation) {
            task = null;
            operation = 0;
        }
    }

    public static void onAck(PacketByteBuf data) {
        try {
            NbtCompound ack = data.readNbtCompound();
            if (ack == null || data.isReadable() || !ack.contains("Operation", 4) ||
                    !ack.contains("Status", 8) || !ack.contains("Applied", 3) || !ack.contains("Message", 8)) return;
            long ackOperation = ack.getLong("Operation");
            String status = ack.getString("Status");
            int applied = ack.getInt("Applied");
            String message = ack.getString("Message");
            Minecraft.getInstance().execute(() -> {
                if ("Rejected".equals(status)) {
                    if (rejectedOperation == ackOperation) return;
                    rejectedOperation = ackOperation;
                }
                if (Minecraft.getInstance().player != null) {
                    Minecraft.getInstance().player.sendMessage(new LiteralText("[Kisde-Carpet] " + message + " (" + applied + " updates)."));
                }
                if ("Rejected".equals(status) && operation == ackOperation && task != null) {
                    ((AssistedPasteTask) task).bulletcarpet$markOperationClosed();
                    task.stop();
                }
            });
        } catch (Exception ignored) {
        }
    }
}
