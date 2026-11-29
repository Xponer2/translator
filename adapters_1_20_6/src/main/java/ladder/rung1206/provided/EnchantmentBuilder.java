/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 1.21's {@code Enchantment.Builder} (a P row) over 1.20.6's enchantment definition: the definition, the exclusive set and
 * the effects an enchantment is made of (fabric's EnchantmentEvents.MODIFY hands one to its listeners; its accessor
 * reads these fields by name). {@code build} makes a 1.20.6 enchantment of them (DataEnchantments.create).
 */
public class EnchantmentBuilder {
    private final Enchantment.EnchantmentDefinition definition;
    private HolderSet<Enchantment> exclusiveSet = HolderSet.direct();
    private final Map<DataComponentType<?>, List<?>> effectLists = new HashMap<>();
    private final DataComponentMap.Builder effectMapBuilder = DataComponentMap.builder();

    public EnchantmentBuilder(Enchantment.EnchantmentDefinition definition) {
        this.definition = definition;
    }

    public EnchantmentBuilder exclusiveWith(HolderSet<Enchantment> set) {
        this.exclusiveSet = set;
        return this;
    }

    /** 1.21's {@code withEffect(type, effect)} of an unconditional list component */
    public <E> EnchantmentBuilder withEffect(DataComponentType<List<E>> type, E effect) {
        this.getEffectsList(type).add(effect);
        return this;
    }

    public <E> EnchantmentBuilder withSpecialEffect(DataComponentType<E> type, E effect) {
        this.effectMapBuilder.set(type, effect);
        return this;
    }

    /** the type's effect list, made (and put in the map) the first time */
    @SuppressWarnings("unchecked")
    private <E> List<E> getEffectsList(DataComponentType<List<E>> type) {
        return (List<E>) this.effectLists.computeIfAbsent(type, t -> {
            ArrayList<E> list = new ArrayList<>();
            this.effectMapBuilder.set(type, list);
            return list;
        });
    }

    /** 1.21's {@code build(id)}: the enchantment of these parts, its description of the id's translation key */
    public Enchantment build(ResourceLocation id) {
        return ladder.rung1206.enchantment.DataEnchantments.create(Component.translatable(net.minecraft.Util.makeDescriptionId("enchantment", id)),
                this.definition, this.exclusiveSet, this.effectMapBuilder.build());
    }
}
