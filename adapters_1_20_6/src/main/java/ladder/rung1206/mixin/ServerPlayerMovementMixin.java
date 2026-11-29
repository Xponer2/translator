/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 1.21's {@code ServerPlayer.lastKnownClientMovement} (a mod's mixin keeps the movement there) and
 * {@code adjustSpawnLocation(level, pos)} on 1.20.6 (added; the constructor in 1.21's shape calls it: ServerPlayerShape).
 */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMovementMixin {
    public Vec3 lastKnownClientMovement = Vec3.ZERO;

    @Shadow
    private void fudgeSpawnLocation(ServerLevel level) {
    }

    /** where a new player spawns about the level's spawn: 1.20.6's search (it moves the player there), that block */
    protected BlockPos adjustSpawnLocation(ServerLevel level, BlockPos pos) {
        this.fudgeSpawnLocation(level);
        return ((ServerPlayer) (Object) this).blockPosition();
    }
}
