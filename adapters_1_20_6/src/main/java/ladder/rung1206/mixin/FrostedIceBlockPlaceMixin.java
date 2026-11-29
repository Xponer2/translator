/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.21's frosted ice has its own onPlace (it schedules its melting there; the mods' point: sounds' freeze sound); 1.20.6's
 * frost walker schedules it itself, so the override is the inherited one (no second schedule).
 */
@Mixin(value = net.minecraft.world.level.block.FrostedIceBlock.class, priority = 500)
abstract class FrostedIceBlockPlaceMixin extends IceBlock {
    FrostedIceBlockPlaceMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
    }
}
