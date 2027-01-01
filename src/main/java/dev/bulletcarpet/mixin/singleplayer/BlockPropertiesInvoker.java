package dev.bulletcarpet.mixin.singleplayer;

import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Block.class)
public interface BlockPropertiesInvoker {
    @Invoker("setOpacity")
    Block kisde$setLightOpacity(int opacity);

    @Invoker("setTicksRandomly")
    Block kisde$setTickRandomly(boolean shouldTick);
}
