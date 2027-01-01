package dev.bulletcarpet.mixin.singleplayer;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.WorldChunk;

@Mixin(ServerChunkCache.class)
public interface ChunkProviderServerAccessor {
    @Accessor("chunksToUnload")
    Set<Long> kisde$getDroppedChunks();

    @Accessor("chunks")
    Long2ObjectMap<WorldChunk> kisde$getLoadedChunks();

    @Accessor("generator")
    ChunkGenerator kisde$getChunkGenerator();
}
