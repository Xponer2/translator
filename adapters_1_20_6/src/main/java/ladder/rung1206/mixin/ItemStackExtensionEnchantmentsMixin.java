/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;

/**
 * NeoForge 21's {@code IItemStackExtension.getAllEnchantments(lookup)} on 20.6: 20.6's of the stack (its enchantments with
 * the ones its item gives; 20.6's registry of enchantments is built in). 1.21's enchantment iteration calls it (Quark wraps
 * that call): EnchantmentHelper's in 1.21's shape (IterationShape, AddedEnchantmentHelper) too.
 */
@Mixin(value = IItemStackExtension.class, priority = 1)
interface ItemStackExtensionEnchantmentsMixin {
    default ItemEnchantments getAllEnchantments(HolderLookup.RegistryLookup<Enchantment> lookup) {
        return ((IItemStackExtension) (Object) this).getAllEnchantments();
    }
}
