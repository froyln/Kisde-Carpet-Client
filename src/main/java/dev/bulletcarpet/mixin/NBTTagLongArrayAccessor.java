package dev.bulletcarpet.mixin;

import net.minecraft.nbt.NbtLongArray;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(NbtLongArray.class)
public interface NBTTagLongArrayAccessor {
    @Accessor("value")
    long[] bulletcarpet$getData();
}
