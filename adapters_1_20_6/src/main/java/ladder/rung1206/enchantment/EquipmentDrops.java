/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Helpers of 1.21's EnchantmentHelper.processEquipmentDropChance in 1.21's shape (AddedEnchantmentHelper). It names no
 * carried class the game's code would load: a pack whose mods never name EnchantedItemInUse carries no copy of it (the
 * lambdas get null for it then; the mob drops run on every pack).
 */
public final class EquipmentDrops {
    private EquipmentDrops() {
    }

    /** the level of the enchantment the attacker's loop passed, before a mod's handler changed it (the 1.21 lambda's body adds the change) */
    public static final ThreadLocal<int[]> PASSED = ThreadLocal.withInitial(() -> new int[1]);

    /** 1.21's {@code new EnchantedItemInUse(stack, slot, owner)} when the pack carries it, else null */
    public static ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse inUse(ItemStack stack, EquipmentSlot slot, LivingEntity owner) {
        return EnchantHelpers.carriedInUse() ? new ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse(stack, slot, owner) : null;
    }
}
