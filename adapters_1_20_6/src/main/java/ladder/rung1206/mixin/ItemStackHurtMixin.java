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

import ladder.rung1206.misc.ItemHooks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

/** NeoForge 21's ItemStack.canBeHurtBy(source): the item's canBeHurtBy(stack, source) first (ItemHooks) */
@Mixin(ItemStack.class)
abstract class ItemStackHurtMixin {
    @Inject(method = "canBeHurtBy", at = @At("HEAD"), cancellable = true)
    private void ladder$itemCanBeHurtBy(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (!ItemHooks.of(self).canBeHurtBy(self, source)) {
            cir.setReturnValue(false);
        }
    }
}
