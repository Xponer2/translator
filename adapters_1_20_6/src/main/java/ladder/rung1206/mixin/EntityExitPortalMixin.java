/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.llamalad7.mixinextras.sugar.Local;

import ladder.rung1206.portal.NetherPortalExits;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.PortalForcer;

/**
 * 1.20.6's exit portal search goes through 1.21's NetherPortalBlock.getExitPortal (a mod's point: netherportalfix's return
 * portal); the portal block it finds becomes 1.20.6's rectangle with its chunk ticket, as 1.20.6's findPortalAround does.
 */
@Mixin(Entity.class)
abstract class EntityExitPortalMixin {
    @Shadow
    protected BlockPos portalEntrancePos;

    @Redirect(method = "getExitPortal", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/portal/PortalForcer;findPortalAround(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/level/border/WorldBorder;)Ljava/util/Optional;"))
    private Optional<BlockUtil.FoundRectangle> ladder$exitBy121(PortalForcer forcer, BlockPos exitPos, boolean isNether, WorldBorder border,
            @Local(argsOnly = true) ServerLevel level) {
        Entity self = (Entity) (Object) this;
        BlockPos entry = this.portalEntrancePos != null ? this.portalEntrancePos : self.blockPosition();
        Optional<BlockPos> found = ((NetherPortalExits) Blocks.NETHER_PORTAL).ladder$closestExit(level, self, entry, exitPos, isNether, border);
        return found.map(pos -> {
            level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(pos), 3, pos);
            BlockState state = level.getBlockState(pos);
            if (!state.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
                // (a mod's search gave a block that isn't a portal's: 1.20.6's own search)
                return forcer.findPortalAround(exitPos, isNether, border).orElse(null);
            }
            return BlockUtil.getLargestRectangleAround(pos, state.getValue(BlockStateProperties.HORIZONTAL_AXIS), 21, Direction.Axis.Y, 21,
                    p -> level.getBlockState(p) == state);
        });
    }
}
