/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ladder.rung1206.misc.SoilHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.IPlantable;
import net.neoforged.neoforge.common.util.TriState;

/**
 * 20.6's canSustainPlant of an IPlantable asks NeoForge 21's of the plant's state first (a converted mod's block or
 * block interface overrides that one, Zeta's): its yes or no, else 20.6's own rules.
 */
@Mixin(Block.class)
abstract class BlockSoilMixin {
    @Inject(method = "canSustainPlant", at = @At("HEAD"), cancellable = true)
    private void ladder$upperSoil(BlockState state, BlockGetter level, BlockPos pos, Direction facing, IPlantable plantable, CallbackInfoReturnable<Boolean> cir) {
        TriState answer = ((SoilHooks) this).canSustainPlant(state, level, pos, facing, plantable.getPlant(level, pos.relative(facing)));
        if (answer != TriState.DEFAULT) {
            cir.setReturnValue(answer == TriState.TRUE);
        }
    }
}
