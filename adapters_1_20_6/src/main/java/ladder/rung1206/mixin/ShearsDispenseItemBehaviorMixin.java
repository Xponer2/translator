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

import ladder.rung1206.misc.DispenseAdapters;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;

/** the shears of a dispense in progress, for 1.21's tryShearLivingEntity(level, pos, shears) (an A row's plan) */
@Mixin(value = ShearsDispenseItemBehavior.class, priority = 500)
abstract class ShearsDispenseItemBehaviorMixin {
    @Inject(method = "execute", at = @At("HEAD"))
    private void ladder$shears(BlockSource source, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        DispenseAdapters.setShears(stack);
    }

    @Inject(method = "execute", at = @At("RETURN"))
    private void ladder$shearsDone(BlockSource source, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        DispenseAdapters.setShears(null);
    }
}
