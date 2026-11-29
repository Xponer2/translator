/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * ServerPlayer's constructor in 1.21's shape (an inline-call shape patch in place of 1.20.6's fudgeSpawnLocation(level)):
 * {@code moveTo(adjustSpawnLocation(level, spawn).getBottomCenter(), 0, 0)}, the calls a mod's mixin aims at (servercore
 * skips the search there); 1.20.6's search (adjustSpawnLocation) puts the player at the same place.
 */
public final class ServerPlayerShape {
    private ServerPlayerShape() {
    }

    public static void fudgeSpawnLocation(ServerPlayer player, ServerLevel level) {
        ServerPlayerAdded self = (ServerPlayerAdded) (Object) player;
        self.moveTo(Vec3.atBottomCenterOf(self.adjustSpawnLocation(level, level.getSharedSpawnPos())), 0.0F, 0.0F);
    }
}
