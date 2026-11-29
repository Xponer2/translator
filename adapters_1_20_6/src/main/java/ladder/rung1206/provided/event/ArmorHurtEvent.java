/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided.event;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

/**
 * NeoForge 21's {@code ArmorHurtEvent} (a P row): the durability each worn armour piece loses from a hit, which a
 * listener may change or cancel (ArmorHurtMixin posts it where 1.20.6 damages the armour, and applies its result).
 */
public class ArmorHurtEvent extends LivingEvent implements ICancellableEvent {
    public static class ArmorEntry {
        public ItemStack armorItemStack;
        public final float originalDamage;
        public float newDamage;

        public ArmorEntry(ItemStack armorStack, float damage) {
            this.armorItemStack = armorStack;
            this.originalDamage = damage;
            this.newDamage = damage;
        }
    }

    private final EnumMap<EquipmentSlot, ArmorEntry> armorEntries;

    public ArmorHurtEvent(EnumMap<EquipmentSlot, ArmorEntry> armorMap, LivingEntity entity) {
        super(entity);
        this.armorEntries = armorMap;
    }

    public ItemStack getArmorItemStack(EquipmentSlot slot) {
        return this.armorEntries.containsKey(slot) ? this.armorEntries.get(slot).armorItemStack : ItemStack.EMPTY;
    }

    public Float getOriginalDamage(EquipmentSlot slot) {
        return this.armorEntries.containsKey(slot) ? this.armorEntries.get(slot).originalDamage : 0.0F;
    }

    public Float getNewDamage(EquipmentSlot slot) {
        return this.armorEntries.containsKey(slot) ? this.armorEntries.get(slot).newDamage : 0.0F;
    }

    public void setNewDamage(EquipmentSlot slot, float damage) {
        if (this.armorEntries.containsKey(slot)) {
            this.armorEntries.get(slot).newDamage = damage;
        }
    }

    public Map<EquipmentSlot, ArmorEntry> getArmorMap() {
        return this.armorEntries;
    }
}
