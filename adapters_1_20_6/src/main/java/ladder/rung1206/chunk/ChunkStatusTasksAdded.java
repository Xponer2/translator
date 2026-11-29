/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.chunk;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.WorldGenContext;

import ladder.rung1206.shape.AddedTo;

/**
 * 1.21's {@code ChunkStatusTasks.lambda$full$2(chunk, context, holder)}, the full chunk a proto chunk became (an add-static
 * shape patch): a mod's point at its end (fabric's lifecycle events of a chunk's level). 1.20.6 makes the full chunk in
 * ChunkMap's protoChunkToFullChunk; it hands the result through this (FullChunkMixin), which gives it back.
 */
@AddedTo("net/minecraft/world/level/chunk/status/ChunkStatusTasks")
public final class ChunkStatusTasksAdded {
    private ChunkStatusTasksAdded() {
    }

    public static ChunkAccess lambda$full$2(ChunkAccess chunk, WorldGenContext context, ChunkHolder holder) {
        return chunk;
    }
}
