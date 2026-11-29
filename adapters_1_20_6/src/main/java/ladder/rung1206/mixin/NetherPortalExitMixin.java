/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Optional;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.portal.NetherPortalExits;
import ladder.rung1206.portal.PortalForcerAdded;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.PortalInfo;

/**
 * 1.21's {@code NetherPortalBlock.getExitPortal(level, entity, pos, exitPos, isNether, border)} on 1.20.6 (added; 1.21's
 * transition is 1.20.6's PortalInfo): its search for the closest portal, a mod's point (netherportalfix wraps the call).
 * The block found goes to 1.20.6's caller (NetherPortalExits.FOUND); the transition stays 1.20.6's own (none here).
 * Priority 1: a mod's mixin injects into the method after it is merged.
 */
@Mixin(value = NetherPortalBlock.class, priority = 1)
abstract class NetherPortalExitMixin implements NetherPortalExits {
    @Nullable
    private PortalInfo getExitPortal(ServerLevel level, Entity entity, BlockPos pos, BlockPos exitPos, boolean isNether, WorldBorder border) {
        NetherPortalExits.FOUND.set(((PortalForcerAdded) (Object) level.getPortalForcer()).findClosestPortalPosition(exitPos, isNether, border));
        return null;
    }

    @Override
    public Optional<BlockPos> ladder$closestExit(ServerLevel level, Entity entity, BlockPos pos, BlockPos exitPos, boolean isNether, WorldBorder border) {
        NetherPortalExits.FOUND.remove();
        this.getExitPortal(level, entity, pos, exitPos, isNether, border);
        Optional<BlockPos> found = NetherPortalExits.take();
        return found == null ? Optional.empty() : found;
    }
}
