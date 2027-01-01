package dev.bulletcarpet.mixin.singleplayer;

import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(World.class)
public interface WorldScheduleAccessor {
    @Accessor("doTicksImmediately")
    void kisde$setScheduledUpdatesAreImmediate(boolean value);
}
