/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.entity;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 1.21 asks an entity for an item's equipment slot (an instance method, a mod's hook sees the entity); 1.20.6's is static.
 * The entity of the call in progress (none: null) is kept here: set by 1.21's calls (an X row) and by 1.20.6's calls in
 * an entity's own methods (EquipmentContextMixin); a mod's hook into the static method takes it as its this (a Z row).
 */
public final class EquipmentContext {
    private static final ThreadLocal<LivingEntity> ENTITY = new ThreadLocal<>();

    private EquipmentContext() {
    }

    /** the entity whose equipment slot is being asked (none: null) */
    public static LivingEntity entity() {
        return ENTITY.get();
    }

    /** 1.21's {@code entity.getEquipmentSlotForItem(stack)}: 1.20.6's, the entity known meanwhile */
    public static EquipmentSlot slotFor(LivingEntity entity, ItemStack stack) {
        LivingEntity outer = ENTITY.get();
        ENTITY.set(entity);
        try {
            return LivingEntity.getEquipmentSlotForItem(stack);
        } finally {
            ENTITY.set(outer);
        }
    }
}
