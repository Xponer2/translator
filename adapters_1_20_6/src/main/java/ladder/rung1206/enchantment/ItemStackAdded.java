/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import ladder.rung1206.shape.AddedTo;

/**
 * The adapters' calls of NeoForge 21's {@code stack.getAllEnchantments(lookup)} (ItemStackExtensionEnchantmentsMixin):
 * the build makes them the call 21's code makes on ItemStack (a mod's injection point).
 */
@AddedTo("net/minecraft/world/item/ItemStack")
public abstract class ItemStackAdded {
    public abstract ItemEnchantments getAllEnchantments(HolderLookup.RegistryLookup<Enchantment> lookup);
}
