/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.portal;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.border.WorldBorder;

import ladder.rung1206.shape.AddedTo;

/** The adapters' calls of 1.21's {@code PortalForcer.findClosestPortalPosition} (PortalForcerClosestMixin): the build makes them PortalForcer's. */
@AddedTo("net/minecraft/world/level/portal/PortalForcer")
public abstract class PortalForcerAdded {
    public abstract Optional<BlockPos> findClosestPortalPosition(BlockPos pos, boolean isNether, WorldBorder border);
}
