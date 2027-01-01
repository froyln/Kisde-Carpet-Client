package dev.bulletcarpet;

import dev.bulletcarpet.mixin.WorldAccessor;
import litematica.world.WorldSchematic;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public final class SchematicWorldAccess {
    private SchematicWorldAccess() {
    }

    public static BlockState getBlockState(WorldSchematic world, BlockPos pos) {
        return ((WorldAccessor) (Object) world).bulletcarpet$getBlockState(pos);
    }

    public static java.util.List<net.minecraft.entity.Entity> getEntities(WorldSchematic world, net.minecraft.util.math.Box bounds) {
        return ((WorldAccessor) (Object) world).bulletcarpet$getEntities(null, bounds);
    }

    public static BlockEntity getTileEntity(WorldSchematic world, BlockPos pos) {
        return ((WorldAccessor) (Object) world).bulletcarpet$getTileEntity(pos);
    }
}
