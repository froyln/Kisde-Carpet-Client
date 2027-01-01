package dev.bulletcarpet.mixin.singleplayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;
import net.minecraft.entity.ai.goal.GoalSelector;

@Mixin(GoalSelector.class)
public interface EntityAITasksAccessor {
    @Accessor("activeGoals")
    Set<?> kisde$getExecutingTaskEntries();
}
