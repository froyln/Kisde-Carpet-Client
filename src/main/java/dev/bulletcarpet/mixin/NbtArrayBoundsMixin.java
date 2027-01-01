package dev.bulletcarpet.mixin;

import dev.bulletcarpet.SharedSchematicValidation;
import java.io.DataInput;
import java.io.IOException;
import net.minecraft.nbt.NbtByteArray;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtLongArray;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({NbtByteArray.class, NbtIntArray.class, NbtLongArray.class})
public abstract class NbtArrayBoundsMixin {
    @Redirect(method = "read", at = @At(value = "INVOKE", target = "Ljava/io/DataInput;readInt()I", ordinal = 0, remap = false))
    private int kisde$boundedArrayLength(DataInput input) throws IOException {
        return SharedSchematicValidation.arrayLength(input.readInt());
    }
}
