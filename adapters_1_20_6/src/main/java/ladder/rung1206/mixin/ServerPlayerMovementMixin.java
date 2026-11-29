/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** 1.21's {@code ServerPlayer.lastKnownClientMovement} on 1.20.6 (added: a mod's mixin keeps the movement there). */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMovementMixin {
    public Vec3 lastKnownClientMovement = Vec3.ZERO;
}
