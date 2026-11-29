/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.misc.SoilHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.util.TriState;

/** NeoForge 21's canSustainPlant of the plant's state on 20.6's IBlockExtension: 21's default, the game decides (priority 1: a mod's mixin may aim at it). */
@Mixin(value = IBlockExtension.class, priority = 1)
interface BlockExtensionSoilMixin extends SoilHooks {
    @Override
    default TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soil, Direction facing, BlockState plant) {
        return TriState.DEFAULT;
    }
}
