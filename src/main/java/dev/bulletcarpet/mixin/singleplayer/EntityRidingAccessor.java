package dev.bulletcarpet.mixin.singleplayer;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityRidingAccessor {
    @Accessor("mount")
    Entity kisde$getRidingEntity();

    @Accessor("mount")
    void kisde$setRidingEntity(Entity ridingEntity);

    @Invoker("removePassenger")
    void kisde$removePassenger(Entity passenger);
}
