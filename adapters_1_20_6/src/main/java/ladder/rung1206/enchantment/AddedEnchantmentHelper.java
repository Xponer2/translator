/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import ladder.rung1206.shape.AddedTo;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * 1.21's static members of EnchantmentHelper that 1.20.6's hasn't, in 1.21's shape: an add-static shape patch copies
 * them into the class (shape-patches.tsv), so the mods' mixins find their points in them (each stack's enchantments by
 * getOrDefault, the list of finds, the entity's random); the adapters' calls of them are the class's (AddedTo). No
 * local or parameter of a carried type (the game loads the class without the pack's carried classes).
 */
@AddedTo("net/minecraft/world/item/enchantment/EnchantmentHelper")
public final class AddedEnchantmentHelper {
    private AddedEnchantmentHelper() {
    }

    /** 1.21's {@code getRandomItemWith(effect, entity, filter)}: an equipped stack with that effect, at random */
    public static Optional<Object> getRandomItemWith(DataComponentType<?> componentType, LivingEntity entity, Predicate<ItemStack> filter) {
        List<Object> list = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (filter.test(stack)) {
                ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                    if (EnchantHelpers.randomSearchMatches(entry.getKey(), componentType, slot, entity)) {
                        list.add(EnchantHelpers.inUse(stack, slot, entity));
                    }
                }
            }
        }
        return Util.getRandomSafe(list, entity.getRandom());
    }

    /**
     * 1.21's {@code getAvailableEnchantmentResults(power, stack, possible)}: of the candidates, those the stack may take at
     * the table (its filter: 1.20.6's test, a book's allowed enchantments or the item's own), each at its highest level
     * the power reaches. 1.20.6's own table method calls it with its candidates (EnchantmentTableMixin), so the mods'
     * points (fabric's filter, VanillaBackport's) see the table. No lambda: the method is copied into the game class.
     */
    public static List<net.minecraft.world.item.enchantment.EnchantmentInstance> getAvailableEnchantmentResults(int power, ItemStack stack,
            java.util.stream.Stream<Holder<Enchantment>> possible) {
        List<net.minecraft.world.item.enchantment.EnchantmentInstance> list = new ArrayList<>();
        boolean book = stack.is(net.minecraft.world.item.Items.BOOK);
        possible.filter(new TableCandidate(stack, book)).forEach(new HighestLevel(power, list));
        return list;
    }

    /** 1.20.6's test of a table candidate for a stack */
    public record TableCandidate(ItemStack stack, boolean book) implements Predicate<Holder<Enchantment>> {
        @Override
        public boolean test(Holder<Enchantment> holder) {
            Enchantment enchantment = holder.value();
            return this.book && enchantment.isAllowedOnBooks() || enchantment.canApplyAtEnchantingTable(this.stack) && enchantment.isPrimaryItem(this.stack);
        }
    }

    /** a candidate's highest level the power reaches, into the list */
    public record HighestLevel(int power, List<net.minecraft.world.item.enchantment.EnchantmentInstance> list)
            implements java.util.function.Consumer<Holder<Enchantment>> {
        @Override
        public void accept(Holder<Enchantment> holder) {
            Enchantment enchantment = holder.value();
            for (int level = enchantment.getMaxLevel(); level > enchantment.getMinLevel() - 1; level--) {
                if (this.power >= enchantment.getMinCost(level) && this.power <= enchantment.getMaxCost(level)) {
                    this.list.add(new net.minecraft.world.item.enchantment.EnchantmentInstance(enchantment, level));
                    break;
                }
            }
        }
    }

    /** 1.21's {@code runIterationOnEquipment(entity, visitor)}: each equipped stack through runIterationOnItem (accessories aims at both) */
    public static void runIterationOnEquipment(LivingEntity entity, ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantmentHelper$EnchantmentInSlotVisitor visitor) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            runIterationOnItem(entity.getItemBySlot(slot), slot, entity, visitor);
        }
    }

    /** 1.21's {@code runIterationOnItem(stack, slot, entity, visitor)}: each enchantment of the stack that acts in the slot */
    public static void runIterationOnItem(ItemStack stack, EquipmentSlot slot, LivingEntity entity, ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantmentHelper$EnchantmentInSlotVisitor visitor) {
        // 1.21's shape: the stack's enchantments (NeoForge's getAllEnchantments: Quark's point), each that matches the
        // slot (accessories' point) visited with the stack in use
        if (!stack.isEmpty()) {
            ItemEnchantments enchantments = ((ItemStackAdded) (Object) stack).getAllEnchantments(ladder.rung1206.misc.SmallAdapters.enchantmentLookup());
            ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse inUse =
                    new ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse(stack, slot, entity);
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                Holder<Enchantment> holder = entry.getKey();
                if (((EnchantmentAdded) (Object) holder.value()).matchingSlot(slot)) {
                    visitor.accept(holder, entry.getIntValue(), inUse);
                }
            }
        }
    }

    /** 1.21's {@code getFishingTimeReduction(level, rod, fisher)}: lure's five seconds a level (1.20.6's fishing rod asks it: FishingRodMixin) */
    public static float getFishingTimeReduction(net.minecraft.server.level.ServerLevel level, ItemStack rod, net.minecraft.world.entity.Entity fisher) {
        return EnchantHelpers.getFishingTimeReduction(level, rod, fisher);
    }

    /** 1.21's {@code getFishingLuckBonus(level, rod, fisher)}: luck of the sea's level (1.20.6's fishing rod asks it: FishingRodMixin) */
    public static int getFishingLuckBonus(net.minecraft.server.level.ServerLevel level, ItemStack rod, net.minecraft.world.entity.Entity fisher) {
        return EnchantHelpers.getFishingLuckBonus(level, rod, fisher);
    }

    /** 1.21's {@code doPostAttackEffectsWithItemSource(level, target, source, weapon)}: 1.20.6's post-hurt effects of the target and the weapon */
    public static void doPostAttackEffectsWithItemSource(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity target,
            net.minecraft.world.damagesource.DamageSource source, ItemStack weapon) {
        ladder.rung1206.misc.EnchantmentEffects.doPostAttackEffectsWithItemSource(level, target, source, weapon);
    }

    /** 1.21's {@code doPostAttackEffects(level, target, source)} */
    public static void doPostAttackEffects(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity target, net.minecraft.world.damagesource.DamageSource source) {
        ladder.rung1206.misc.EnchantmentEffects.doPostAttackEffects(level, target, source);
    }

    /** 1.21's {@code tickEffects(level, entity)} */
    public static void tickEffects(net.minecraft.server.level.ServerLevel level, LivingEntity entity) {
        EnchantHelpers.tickEffects(level, entity);
    }

    /** 1.21's {@code processProjectileCount(level, weapon, shooter, count)}: multishot's two more (1.21's draw calls it: ProjectileDrawMixin) */
    public static int processProjectileCount(net.minecraft.server.level.ServerLevel level, ItemStack weapon, net.minecraft.world.entity.Entity shooter, int count) {
        return EnchantHelpers.processProjectileCount(level, weapon, shooter, count);
    }

    /**
     * 1.21's {@code processEquipmentDropChance(level, entity, source, chance)}: the victim's and the attacker's enchantments
     * through 1.21's lambdas (a mod's point); 1.20.6's own looting stays in its formula (Mob.dropCustomDeathLoot), so this
     * adds only what a mod's handler changed of a looting level (EquipmentDropMixin). The equipment is walked here (no
     * visitor: the carried visitor type isn't on every pack).
     */
    public static float processEquipmentDropChance(net.minecraft.server.level.ServerLevel level, LivingEntity entity, net.minecraft.world.damagesource.DamageSource source,
            float chance) {
        org.apache.commons.lang3.mutable.MutableFloat value = new org.apache.commons.lang3.mutable.MutableFloat(chance);
        net.minecraft.util.RandomSource random = entity.getRandom();
        net.minecraft.core.HolderLookup.RegistryLookup<Enchantment> lookup = ladder.rung1206.misc.SmallAdapters.enchantmentLookup();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : ((ItemStackAdded) (Object) stack).getAllEnchantments(lookup).entrySet()) {
                if (((EnchantmentAdded) (Object) entry.getKey().value()).matchingSlot(slot)) {
                    lambda$processEquipmentDropChance$24(level, entity, source, value, random, entry.getKey(), entry.getIntValue(), EquipmentDrops.inUse(stack, slot, entity));
                }
            }
        }
        if (source.getEntity() instanceof LivingEntity attacker) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack stack = attacker.getItemBySlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                for (Object2IntMap.Entry<Holder<Enchantment>> entry : ((ItemStackAdded) (Object) stack).getAllEnchantments(lookup).entrySet()) {
                    if (((EnchantmentAdded) (Object) entry.getKey().value()).matchingSlot(slot)) {
                        EquipmentDrops.PASSED.get()[0] = entry.getIntValue();
                        lambda$processEquipmentDropChance$26(level, entity, source, value, random, entry.getKey(), entry.getIntValue(), EquipmentDrops.inUse(stack, slot, attacker));
                    }
                }
            }
        }
        return value.floatValue();
    }

    /** 1.21's victim lambda of processEquipmentDropChance: 1.20.6's enchantments change no drop chance of the victim's own */
    public static void lambda$processEquipmentDropChance$24(net.minecraft.server.level.ServerLevel level, LivingEntity entity, net.minecraft.world.damagesource.DamageSource source,
            org.apache.commons.lang3.mutable.MutableFloat chance, net.minecraft.util.RandomSource random, Holder<Enchantment> holder, int lvl,
            ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse item) {
    }

    /** 1.21's attacker lambda: looting's hundredth a level, for the levels a mod's handler added (1.20.6's formula has the rest) */
    public static void lambda$processEquipmentDropChance$26(net.minecraft.server.level.ServerLevel level, LivingEntity entity, net.minecraft.world.damagesource.DamageSource source,
            org.apache.commons.lang3.mutable.MutableFloat chance, net.minecraft.util.RandomSource random, Holder<Enchantment> holder, int lvl,
            ladder.carried_1_20_6.net.minecraft.world.item.enchantment.EnchantedItemInUse item) {
        if (holder.value() == net.minecraft.world.item.enchantment.Enchantments.LOOTING) {
            chance.add(0.01F * (lvl - EquipmentDrops.PASSED.get()[0]));
        }
    }
}
