/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import ladder.rung1206.shape.AddedTo;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * The members an adapters' mixin adds to Enchantment (EnchantmentMatchingMixin), for the adapters' templates: the build
 * turns a cast to this class and its calls into Enchantment's own, so the bytecode makes 1.21's call (a mod's point).
 * Never instantiated.
 */
@AddedTo("net/minecraft/world/item/enchantment/Enchantment")
public abstract class EnchantmentAdded {
    private EnchantmentAdded() {
    }

    /** 1.21's {@code Enchantment.matchingSlot(slot)} */
    public abstract boolean matchingSlot(EquipmentSlot slot);
}
