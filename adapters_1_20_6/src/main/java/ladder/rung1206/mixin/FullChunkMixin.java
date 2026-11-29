/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import ladder.rung1206.chunk.ChunkStatusTasksAdded;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.WorldGenContext;

/** 1.20.6's full chunk of a proto chunk goes through 1.21's ChunkStatusTasks.lambda$full$2 (a mod's point there). */
@Mixin(ChunkMap.class)
abstract class FullChunkMixin {
    @Shadow
    private WorldGenContext worldGenContext;

    @ModifyReturnValue(method = "lambda$protoChunkToFullChunk$35", at = @At("RETURN"))
    private ChunkAccess ladder$full(ChunkAccess full, ChunkHolder holder, ChunkAccess proto) {
        return ChunkStatusTasksAdded.lambda$full$2(full, this.worldGenContext, holder);
    }
}
