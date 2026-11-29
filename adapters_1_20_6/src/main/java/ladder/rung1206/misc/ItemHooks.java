/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import java.util.List;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * NeoForge 21's IItemExtension hooks NeoForge 20.6 hasn't, which ItemExtensionHooksMixin gives IItemExtension as default
 * methods (an item overrides them, a mod's mixin injects into them): the adapters call them through this interface.
 */
public interface ItemHooks {
    /** whether the stack (an item entity of it) may be hurt by the source; ItemStack.canBeHurtBy asks it first */
    boolean canBeHurtBy(ItemStack stack, DamageSource source);

    /** the stack the enchanting table's enchantments make of it (a book becomes an enchanted book) */
    ItemStack applyEnchantments(ItemStack stack, List<EnchantmentInstance> enchantments);

    static ItemHooks of(ItemStack stack) {
        return (ItemHooks) stack.getItem();
    }
}
