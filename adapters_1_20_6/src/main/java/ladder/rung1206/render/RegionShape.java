/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * The template of 1.21's chunk region of a section (RenderRegionCache.createRegion; a replace-body shape patch of
 * 1.20.6's, the cache its object): 1.21 takes each chunk's render copy from a chunk info local, the section's own
 * chunk's info the first, where fabric's block view API copies the chunks' render data (its {@code @Local(ordinal = 1)}
 * ChunkInfo at {@code renderChunk()}; its second return is the region). 1.20.6's region otherwise: the chunks around
 * the box, none when all their sections in it are empty (NeoForge's nullForEmpty), the model data snapshot.
 */
public final class RegionShape {
    private RegionShape() {
    }

    /** 1.21's section of a region (an A row's plan: a mixin's handler of 1.21's createRegion(level, section, nullForEmpty)): the box's first corner's */
    public static SectionPos section(BlockPos from) {
        return SectionPos.of(from);
    }

    public static RenderChunkRegion createRegion(RenderRegionCache cache, Level level, BlockPos from, BlockPos to, int radius, boolean nullForEmpty) {
        int minX = SectionPos.blockToSectionCoord(from.getX() - radius);
        int minZ = SectionPos.blockToSectionCoord(from.getZ() - radius);
        int maxX = SectionPos.blockToSectionCoord(to.getX() + radius);
        int maxZ = SectionPos.blockToSectionCoord(to.getZ() + radius);
        RenderRegionCache.ChunkInfo[][] infos = new RenderRegionCache.ChunkInfo[maxX - minX + 1][maxZ - minZ + 1];
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                long key = ChunkPos.asLong(x, z);
                RenderRegionCache.ChunkInfo cached = cache.chunkInfoCache.get(key);
                if (cached == null) {
                    cached = new RenderRegionCache.ChunkInfo(level.getChunk(x, z));
                    cache.chunkInfoCache.put(key, cached);
                }
                infos[x - minX][z - minZ] = cached;
            }
        }
        if (nullForEmpty && RenderRegionCache.isAllEmpty(from, to, minX, minZ, infos)) {
            return null;
        }
        // (the section's own chunk's info first, as 1.21's: the chunk infos' ordinal 0, each chunk's the next)
        RenderRegionCache.ChunkInfo own = infos[SectionPos.blockToSectionCoord(from.getX()) - minX][SectionPos.blockToSectionCoord(from.getZ()) - minZ];
        RenderChunk[][] chunks = new RenderChunk[maxX - minX + 1][maxZ - minZ + 1];
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                RenderRegionCache.ChunkInfo info = infos[x - minX][z - minZ];
                chunks[x - minX][z - minZ] = info.renderChunk();
            }
        }
        int minY = SectionPos.blockToSectionCoord(from.getY() - radius);
        int maxY = SectionPos.blockToSectionCoord(to.getY() + radius);
        var modelData = level.getModelDataManager().snapshotSectionRegion(minX, minY, minZ, maxX, maxY, maxZ);
        return new RenderChunkRegion(level, minX, minZ, chunks, modelData);
    }
}
