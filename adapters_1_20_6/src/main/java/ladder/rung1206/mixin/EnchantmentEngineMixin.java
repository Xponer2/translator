/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;

import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.ConditionalEffect;
import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse;
import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import ladder.rung1206.enchantment.EnchantEffects;
import ladder.rung1206.enchantment.EnchantEngine;
import ladder.rung1206.enchantment.EnchantMembers;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;

/**
 * 1.21's members of an enchantment that run its effects (the data effects of an enchantment: DataEnchantments' and what
 * builders added; 1.20.6's own enchantments have none, they act in their code), as 1.21 has them: their effects' conditions
 * checked in their loot context (ConditionalEffect.matches, applyEffects: a mod's points there, dummmmmmy's). Applied only
 * when the pack carries 1.21's effect classes (ShapePlugin): their types are in these members.
 */
@Mixin(value = Enchantment.class, priority = 500)
abstract class EnchantmentEngineMixin {
    private Enchantment ladder$self() {
        return (Enchantment) (Object) this;
    }

    public boolean isImmuneToDamage(ServerLevel level, int enchantmentLevel, Entity entity, DamageSource source) {
        LootContext context = EnchantEngine.damageContext(level, enchantmentLevel, entity, source);
        for (ConditionalEffect<?> effect : EnchantEffects.getEffects(this.ladder$self(), EnchantmentEffectComponents.DAMAGE_IMMUNITY)) {
            if (effect.matches(context)) {
                return true;
            }
        }
        return false;
    }

    public void modifyDamageProtection(ServerLevel level, int enchantmentLevel, ItemStack stack, Entity entity, DamageSource source, MutableFloat value) {
        LootContext context = EnchantEngine.damageContext(level, enchantmentLevel, entity, source);
        for (ConditionalEffect<?> effect : EnchantEffects.getEffects(this.ladder$self(), EnchantmentEffectComponents.DAMAGE_PROTECTION)) {
            if (effect.matches(context)) {
                value.setValue(EnchantEngine.process(effect.effect(), enchantmentLevel, level.getRandom(), value.floatValue()));
            }
        }
    }

    public void modifyEntityFilteredValue(DataComponentType<List<ConditionalEffect<Object>>> type, ServerLevel level, int enchantmentLevel, ItemStack stack,
            Entity entity, MutableFloat value) {
        applyEffects(EnchantEffects.getEffects(this.ladder$self(), type), EnchantEngine.entityContext(level, enchantmentLevel, entity, entity.position()),
                effect -> value.setValue(EnchantEngine.process(effect, enchantmentLevel, level.getRandom(), value.floatValue())));
    }

    public void modifyDamageFilteredValue(DataComponentType<List<ConditionalEffect<Object>>> type, ServerLevel level, int enchantmentLevel, ItemStack stack,
            Entity entity, DamageSource source, MutableFloat value) {
        applyEffects(EnchantEffects.getEffects(this.ladder$self(), type), EnchantEngine.damageContext(level, enchantmentLevel, entity, source),
                effect -> value.setValue(EnchantEngine.process(effect, enchantmentLevel, level.getRandom(), value.floatValue())));
    }

    public void tick(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
        applyEffects(EnchantEffects.getEffects(this.ladder$self(), EnchantmentEffectComponents.TICK),
                EnchantEngine.entityContext(level, enchantmentLevel, entity, entity.position()),
                effect -> EnchantEngine.apply(effect, level, enchantmentLevel, item, entity, entity.position()));
    }

    public void onProjectileSpawned(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
        applyEffects(EnchantEffects.getEffects(this.ladder$self(), EnchantmentEffectComponents.PROJECTILE_SPAWNED),
                EnchantEngine.entityContext(level, enchantmentLevel, entity, entity.position()),
                effect -> EnchantEngine.apply(effect, level, enchantmentLevel, item, entity, entity.position()));
    }

    public void runLocationChangedEffects(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, LivingEntity entity) {
        EquipmentSlot slot = item.inSlot();
        if (slot == null) {
            return;
        }
        Enchantment self = this.ladder$self();
        if (!EnchantMembers.matchingSlot(self, slot)) {
            Set<EnchantmentLocationBasedEffect> on = EnchantEngine.removeActive(entity, self);
            if (on != null) {
                on.forEach(effect -> effect.onDeactivated(item, entity, entity.position(), enchantmentLevel));
            }
            return;
        }
        Set<EnchantmentLocationBasedEffect> on = EnchantEngine.active(entity, self, false);
        for (ConditionalEffect<EnchantmentLocationBasedEffect> conditional : EnchantEffects.getEffects(self, EnchantmentEffectComponents.LOCATION_CHANGED)) {
            EnchantmentLocationBasedEffect effect = conditional.effect();
            boolean wasOn = on != null && on.contains(effect);
            if (conditional.matches(EnchantEngine.locationContext(level, enchantmentLevel, entity, wasOn))) {
                if (!wasOn) {
                    on = EnchantEngine.active(entity, self, true);
                    on.add(effect);
                }
                effect.onChangedBlock(level, enchantmentLevel, item, entity, entity.position(), !wasOn);
            } else if (on != null && on.remove(effect)) {
                effect.onDeactivated(item, entity, entity.position(), enchantmentLevel);
            }
        }
        if (on != null && on.isEmpty()) {
            EnchantEngine.removeActive(entity, self);
        }
    }

    /** 1.21's {@code Enchantment.applyEffects}: each effect whose condition holds in the context, given to the applier */
    private static <T> void applyEffects(List<ConditionalEffect<T>> effects, LootContext context, Consumer<T> applier) {
        for (ConditionalEffect<T> effect : effects) {
            if (effect.matches(context)) {
                applier.accept(effect.effect());
            }
        }
    }
}
