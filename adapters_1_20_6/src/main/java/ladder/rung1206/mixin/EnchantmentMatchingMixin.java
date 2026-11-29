/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.enchantment.EnchantMembers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/** 1.21's {@code Enchantment.matchingSlot(slot)} on 1.20.6 (added to the class): whether the enchantment acts in the slot (1.20.6's definition's slots). */
@Mixin(Enchantment.class)
abstract class EnchantmentMatchingMixin {
    public boolean matchingSlot(EquipmentSlot slot) {
        return EnchantMembers.matchingSlot((Enchantment) (Object) this, slot);
    }
}
