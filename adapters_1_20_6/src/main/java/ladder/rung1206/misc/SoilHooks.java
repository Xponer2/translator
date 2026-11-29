/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.TriState;

/**
 * NeoForge 21's {@code IBlockExtension.canSustainPlant(state, level, soil, facing, plant)} (BlockExtensionSoilMixin gives it
 * to IBlockExtension as 21's default, DEFAULT): a mod's block or block interface overrides it; 20.6's canSustainPlant of an
 * IPlantable asks it first (BlockSoilMixin).
 */
public interface SoilHooks {
    TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soil, Direction facing, BlockState plant);
}
