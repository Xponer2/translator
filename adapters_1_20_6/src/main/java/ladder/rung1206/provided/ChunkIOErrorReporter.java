/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

/**
 * 1.21's {@code ChunkIOErrorReporter} (a P row): what a chunk storage reports a failed load or save to. 1.20.6's storages
 * log them themselves; a mod's storage of 1.21's shape gets none (null) from the A row, as 1.20.6 has no reporter.
 */
public interface ChunkIOErrorReporter {
    void reportChunkLoadFailure(Throwable error, RegionStorageInfo info, ChunkPos pos);

    void reportChunkSaveFailure(Throwable error, RegionStorageInfo info, ChunkPos pos);

    static ReportedException createMisplacedChunkReport(ChunkPos pos, ChunkPos expected) {
        CrashReport report = CrashReport.forThrowable(new IllegalStateException("Retrieved chunk position " + pos + " does not match requested " + expected), "Chunk found in invalid location");
        report.addCategory("Misplaced Chunk").setDetail("Stored Position", pos::toString);
        return new ReportedException(report);
    }

    default void reportMisplacedChunk(ChunkPos pos, ChunkPos expected, RegionStorageInfo info) {
        this.reportChunkLoadFailure(createMisplacedChunkReport(pos, expected), info, expected);
    }
}
