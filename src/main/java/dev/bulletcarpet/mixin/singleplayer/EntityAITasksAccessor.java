package dev.bulletcarpet.mixin.singleplayer;

import net.minecraft.entity.ai.EntityAITasks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(EntityAITasks.class)
public interface EntityAITasksAccessor {
    @Accessor("executingTaskEntries")
    Set<?> kisde$getExecutingTaskEntries();
}
