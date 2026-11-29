/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.portal;

import java.util.Optional;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.border.WorldBorder;

/**
 * 1.21's nether portal exit search on 1.20.6: NetherPortalBlock.getExitPortal (NetherPortalExitMixin) finds the closest
 * portal by PortalForcer.findClosestPortalPosition, the call a mod wraps (netherportalfix: the portal the player came
 * from); 1.20.6's Entity.getExitPortal asks it (EntityExitPortalMixin) and makes 1.20.6's rectangle of it.
 */
public interface NetherPortalExits {
    /** the closest portal's block the 1.21 search found (its INVOKE in getExitPortal, a mod's handler on it) */
    Optional<BlockPos> ladder$closestExit(ServerLevel level, Entity entity, BlockPos pos, BlockPos exitPos, boolean isNether, WorldBorder border);

    /** the hand-over from the 1.21-shaped getExitPortal to its caller on this thread */
    ThreadLocal<Optional<BlockPos>> FOUND = new ThreadLocal<>();

    @Nullable
    static Optional<BlockPos> take() {
        Optional<BlockPos> found = FOUND.get();
        FOUND.remove();
        return found;
    }
}
