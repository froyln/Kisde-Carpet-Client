package dev.bulletcarpet.mixin;

import litematica.scheduler.tasks.TaskPasteSchematicPerChunkBase;
import litematica.util.value.ReplaceBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TaskPasteSchematicPerChunkBase.class, remap = false)
public interface TaskPasteSchematicPerChunkBaseAccessor {
    @Accessor("changedBlockOnly") boolean bulletcarpet$getChangedBlockOnly();
    @Accessor("replace") ReplaceBehavior bulletcarpet$getReplaceBehavior();
}
