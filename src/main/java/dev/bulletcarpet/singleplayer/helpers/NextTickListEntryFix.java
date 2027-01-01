package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.block.Block;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.math.BlockPos;

public class NextTickListEntryFix<T> extends ScheduledTick {
    public NextTickListEntryFix(BlockPos positionIn, Block blockIn) {
        super(positionIn, blockIn);
    }
}
