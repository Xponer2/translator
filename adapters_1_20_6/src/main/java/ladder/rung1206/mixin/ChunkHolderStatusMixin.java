/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** 1.21's {@code GenerationChunkHolder.isStatusDisallowed(status)} on 1.20.6's ChunkHolder (added: a mod's invoker calls it): the ticket level doesn't reach it. */
@Mixin(ChunkHolder.class)
abstract class ChunkHolderStatusMixin {
    @Shadow
    public abstract int getTicketLevel();

    private boolean isStatusDisallowed(ChunkStatus status) {
        ChunkStatus highest = ChunkLevel.generationStatus(this.getTicketLevel());
        return highest == null || !highest.isOrAfter(status);
    }
}
