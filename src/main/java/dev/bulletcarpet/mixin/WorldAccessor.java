package dev.bulletcarpet.mixin;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(World.class)
public interface WorldAccessor {
    @Invoker("getEntities") java.util.List<net.minecraft.entity.Entity> bulletcarpet$getEntities(net.minecraft.entity.Entity excluded, net.minecraft.util.math.Box bounds);
    @Invoker("getBlockState") BlockState bulletcarpet$getBlockState(BlockPos pos);
    @Invoker("getBlockEntity") BlockEntity bulletcarpet$getTileEntity(BlockPos pos);
}
