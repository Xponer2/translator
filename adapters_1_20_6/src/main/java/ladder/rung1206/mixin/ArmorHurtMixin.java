/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.EnumMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import ladder.rung1206.provided.event.ArmorHurtEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;

/**
 * NeoForge 21's armour damage on 1.20.6: the pieces worn in the hit slots and their damage (1.20.6's: an armour item the
 * source can hurt takes a quarter of the damage, at least one) go through ArmorHurtEvent, then each takes its damage.
 */
@Mixin(value = LivingEntity.class, priority = 500)
abstract class ArmorHurtMixin extends net.minecraft.world.entity.Entity {
    ArmorHurtMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    /**
     * @author ladder
     * @reason NeoForge 21's shape of armour damage (its event over 1.20.6's damage)
     */
    @Overwrite
    protected void doHurtEquipment(DamageSource source, float amount, EquipmentSlot... slots) {
        if (amount <= 0.0F) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        int damage = (int) Math.max(1.0F, amount / 4.0F);
        EnumMap<EquipmentSlot, ArmorHurtEvent.ArmorEntry> armor = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : slots) {
            ItemStack piece = self.getItemBySlot(slot);
            if (!piece.isEmpty()) {
                armor.put(slot, new ArmorHurtEvent.ArmorEntry(piece, piece.getItem() instanceof ArmorItem && piece.canBeHurtBy(source) ? damage : 0));
            }
        }
        ArmorHurtEvent event = NeoForge.EVENT_BUS.post(new ArmorHurtEvent(armor, self));
        if (event.isCanceled()) {
            return;
        }
        event.getArmorMap().forEach((slot, entry) -> {
            if ((int) entry.newDamage > 0) {
                entry.armorItemStack.hurtAndBreak((int) entry.newDamage, self, slot);
            }
        });
    }
}
