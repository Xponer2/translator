/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import java.util.AbstractList;
import java.util.List;
import java.util.concurrent.Executor;

import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LevelLightEngine;

import ladder.rung1206.provided.ChunkStep;

/**
 * The values 1.21's chunk generation pieces take where 1.20.6's take others (the K and D rows of a mod's own world
 * generation: Distant Horizons' regions and chunk holders): a region of a cache of holders as 1.20.6's list of chunks, a
 * chunk holder of its position alone, the executor 1.21's generator runs its noise on.
 */
public final class RegionArgs {
    private RegionArgs() {
    }

    /** 1.21's generator runs createBiomes and fillFromNoise on the background executor (1.20.6 takes it as an argument) */
    public static Executor executor() {
        return Util.backgroundExecutor();
    }

    /**
     * 1.21's {@code new WorldGenRegion(level, cache, step, center)}: 1.20.6's list of the cache's chunks (rows of z, x in
     * each), the center's chunk in the middle; a holder without one gives an empty chunk of its place, made when asked.
     */
    public static List<ChunkAccess> regionChunks(ServerLevel level, ladder.carried_1_20_6.net.minecraft.util.StaticCache2D<?> cache, ChunkStep step, ChunkAccess center) {
        ChunkPos c = center.getPos();
        int r = 0;
        while (r < 64 && cache.contains(c.x + r + 1, c.z)) {
            r++;
        }
        int radius = r, size = 2 * r + 1;
        ChunkAccess[] made = new ChunkAccess[size * size];
        return new AbstractList<>() {
            @Override
            public ChunkAccess get(int index) {
                ChunkAccess chunk = made[index];
                if (chunk == null) {
                    int x = c.x - radius + index % size, z = c.z - radius + index / size;
                    if (x == c.x && z == c.z) {
                        chunk = center;
                    } else {
                        Object holder = cache.contains(x, z) ? cache.get(x, z) : null;
                        chunk = holder instanceof ChunkHolder h ? h.getLastAvailable() : null;
                        if (chunk == null) {
                            chunk = new EmptyLevelChunk(level, new ChunkPos(x, z), level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS));
                        }
                    }
                    made[index] = chunk;
                }
                return chunk;
            }

            @Override
            public int size() {
                return size * size;
            }
        };
    }

    public static ChunkStatus stepStatus(ServerLevel level, ladder.carried_1_20_6.net.minecraft.util.StaticCache2D<?> cache, ChunkStep step, ChunkAccess center) {
        return step.targetStatus();
    }

    public static int stepRadius(ServerLevel level, ladder.carried_1_20_6.net.minecraft.util.StaticCache2D<?> cache, ChunkStep step, ChunkAccess center) {
        return step.blockStateWriteRadius();
    }

    /** 1.21's {@code new GenerationChunkHolder(pos)} (a mod's own holder, which gives its levels itself): 1.20.6's holder of nothing more */
    public static int holderLevel(ChunkPos pos) {
        return net.minecraft.server.level.ChunkLevel.MAX_LEVEL + 1;
    }

    public static LevelHeightAccessor holderHeight(ChunkPos pos) {
        return new LevelHeightAccessor() {
            @Override
            public int getHeight() {
                return 384;
            }

            @Override
            public int getMinBuildHeight() {
                return -64;
            }
        };
    }

    public static LevelLightEngine holderLight(ChunkPos pos) {
        return null;
    }

    public static ChunkHolder.LevelChangeListener holderListener(ChunkPos pos) {
        return (chunk, queueLevel, level, setQueueLevel) -> {
        };
    }

    public static ChunkHolder.PlayerProvider holderPlayers(ChunkPos pos) {
        return (chunk, onlyOnWatchDistanceEdge) -> List.of();
    }

    /** the A row's step of 1.20.6's generation task of a status (its own region writes no farther: radius 0) */
    public static ChunkStep stepOf(ChunkStatus status) {
        return new ChunkStep(status, 0);
    }

    /** the A row's cache of holders, which 1.20.6's task hasn't (a handler of 1.21's task reads the level and region instead) */
    public static ladder.carried_1_20_6.net.minecraft.util.StaticCache2D<?> noCache() {
        return null;
    }

    /** the A row's error reporter of 1.21's section storage: 1.20.6's has none (its storage logs failures itself) */
    public static ladder.rung1206.provided.ChunkIOErrorReporter noReporter() {
        return null;
    }

    /** the D row's name of 1.20.6's save dependency (1.20.6 names each for its debug info; 1.21's take none) */
    public static String saveSource() {
        return "mod";
    }
}
