/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import ladder.rung1206.misc.SmallAdapters;

/**
 * 1.20.6's EnchantmentHelper.runIterationOnItem(visitor, stack) in 1.21's shape (an inline-call shape patch): the stack's
 * enchantments by NeoForge 21's getAllEnchantments(lookup), the call Quark wraps.
 */
public final class IterationShape {
    private IterationShape() {
    }

    public static ItemEnchantments getAllEnchantments(ItemStack stack) {
        return ((ItemStackAdded) (Object) stack).getAllEnchantments(SmallAdapters.enchantmentLookup());
    }
}
