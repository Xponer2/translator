/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Comparator;
import java.util.Optional;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.PortalForcer;

/** 1.21's {@code PortalForcer.findClosestPortalPosition(pos, isNether, border)} on 1.20.6 (added): 1.20.6's portal search, its block. */
@Mixin(PortalForcer.class)
abstract class PortalForcerClosestMixin {
    @Shadow
    @Final
    protected ServerLevel level;

    public Optional<BlockPos> findClosestPortalPosition(BlockPos pos, boolean isNether, WorldBorder border) {
        PoiManager poi = this.level.getPoiManager();
        int radius = isNether ? 16 : 128;
        poi.ensureLoadedAndValid(this.level, pos, radius);
        return poi.getInSquare(type -> type.is(PoiTypes.NETHER_PORTAL), pos, radius, PoiManager.Occupancy.ANY)
                .filter(record -> border.isWithinBounds(record.getPos()))
                .sorted(Comparator.<PoiRecord>comparingDouble(record -> record.getPos().distSqr(pos)).thenComparingInt(record -> record.getPos().getY()))
                .filter(record -> this.level.getBlockState(record.getPos()).hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
                .findFirst()
                .map(PoiRecord::getPos);
    }
}
