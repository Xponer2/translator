/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import ladder.rung1206.shape.AddedTo;

/** The adapters' calls of 1.21's ServerPlayer members the mixins add: the build makes them the calls 1.21 makes on ServerPlayer. */
@AddedTo("net/minecraft/server/level/ServerPlayer")
public abstract class ServerPlayerAdded {
    public abstract BlockPos adjustSpawnLocation(ServerLevel level, BlockPos pos);

    public abstract void moveTo(Vec3 pos, float yRot, float xRot);
}
