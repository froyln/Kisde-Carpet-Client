package dev.bulletcarpet.mixin;

import fi.dy.masa.litematica.selection.AreaSelection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = AreaSelection.class, remap = false)
public interface AreaSelectionOriginAccessor {
    @Invoker("updateCalculatedOrigin") void bulletcarpet$refreshCalculatedOrigin();
}
