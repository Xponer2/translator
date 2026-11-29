/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.misc.ItemHooks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.common.extensions.IItemExtension;

/**
 * NeoForge 21's IItemExtension.canBeHurtBy(stack, source) and applyEnchantments(stack, enchantments) on 20.6, as 21's
 * defaults (priority 1: a mod's mixin, kubejs's, injects into them after they are merged).
 */
@Mixin(value = IItemExtension.class, priority = 1)
interface ItemExtensionHooksMixin extends ItemHooks {
    @Override
    default boolean canBeHurtBy(ItemStack stack, DamageSource source) {
        return true;
    }

    @Override
    default ItemStack applyEnchantments(ItemStack stack, List<EnchantmentInstance> enchantments) {
        if (stack.is(Items.BOOK)) {
            stack = stack.transmuteCopy(Items.ENCHANTED_BOOK, 1);
        }
        for (EnchantmentInstance instance : enchantments) {
            stack.enchant(instance.enchantment, instance.level);
        }
        return stack;
    }
}
