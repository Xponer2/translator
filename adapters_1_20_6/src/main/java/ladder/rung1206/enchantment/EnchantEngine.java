/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;

import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse;
import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import ladder.carried_1_20_6.net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * The parts of 1.21's enchantment effect engine the members EnchantmentEngineMixin gives 1.20.6's enchantments use: the
 * loot contexts their effects' conditions are checked in, the effects' own steps, and 1.21's per-entity record of the
 * location effects that are on. Loaded only when those members run (they need the carried effect classes).
 */
public final class EnchantEngine {
    /** 1.21's {@code LivingEntity.activeLocationDependentEnchantments()} (1.20.6's living entities have no such map) */
    private static final Map<LivingEntity, Map<Enchantment, Set<EnchantmentLocationBasedEffect>>> ACTIVE = new WeakHashMap<>();

    private EnchantEngine() {
    }

    /** 1.21's {@code Enchantment.damageContext} */
    public static LootContext damageContext(ServerLevel level, int enchantmentLevel, Entity entity, DamageSource source) {
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity)
                .withParameter(EnchantLoot.ENCHANTMENT_LEVEL, enchantmentLevel).withParameter(LootContextParams.ORIGIN, entity.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source).withOptionalParameter(LootContextParams.KILLER_ENTITY, source.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, source.getDirectEntity()).create(EnchantLoot.ENCHANTED_DAMAGE);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    /** 1.21's {@code Enchantment.entityContext} */
    public static LootContext entityContext(ServerLevel level, int enchantmentLevel, Entity entity, Vec3 origin) {
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity)
                .withParameter(EnchantLoot.ENCHANTMENT_LEVEL, enchantmentLevel).withParameter(LootContextParams.ORIGIN, origin)
                .create(EnchantLoot.ENCHANTED_ENTITY);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    /** 1.21's {@code Enchantment.locationContext} */
    public static LootContext locationContext(ServerLevel level, int enchantmentLevel, Entity entity, boolean active) {
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity)
                .withParameter(EnchantLoot.ENCHANTMENT_LEVEL, enchantmentLevel).withParameter(LootContextParams.ORIGIN, entity.position())
                .withParameter(EnchantLoot.ENCHANTMENT_ACTIVE, active).create(EnchantLoot.ENCHANTED_LOCATION);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    /** a value effect's step: {@code effect.process(level, random, value)} */
    public static float process(Object effect, int enchantmentLevel, RandomSource random, float value) {
        return ((EnchantmentValueEffect) effect).process(enchantmentLevel, random, value);
    }

    /** an entity effect's step: {@code effect.apply(level, enchantmentLevel, item, entity, origin)} */
    public static void apply(Object effect, ServerLevel level, int enchantmentLevel, Object item, Entity entity, Vec3 origin) {
        ((EnchantmentEntityEffect) effect).apply(level, enchantmentLevel, (EnchantedItemInUse) item, entity, origin);
    }

    /** the location effects of an enchantment on for the entity (made the first time when asked to) */
    public static Set<EnchantmentLocationBasedEffect> active(LivingEntity entity, Enchantment enchantment, boolean make) {
        synchronized (ACTIVE) {
            Map<Enchantment, Set<EnchantmentLocationBasedEffect>> map = ACTIVE.computeIfAbsent(entity, e -> new java.util.HashMap<>());
            return make ? map.computeIfAbsent(enchantment, e -> new it.unimi.dsi.fastutil.objects.ObjectArraySet<>()) : map.get(enchantment);
        }
    }

    /** an enchantment's location effects all off for the entity (they are taken off its record) */
    public static Set<EnchantmentLocationBasedEffect> removeActive(LivingEntity entity, Enchantment enchantment) {
        synchronized (ACTIVE) {
            Map<Enchantment, Set<EnchantmentLocationBasedEffect>> map = ACTIVE.get(entity);
            return map == null ? null : map.remove(enchantment);
        }
    }

    /** the item an effect works with: 1.21's EnchantedItemInUse's stack */
    public static ItemStack stack(Object item) {
        return ((EnchantedItemInUse) item).itemStack();
    }
}
