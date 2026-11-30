/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import java.util.Iterator;
import java.util.Map;
import java.util.function.Predicate;

import ladder.carried_1_20_6.net.neoforged.neoforge.common.util.InsertableLinkedOpenCustomHashSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * NeoForge 21's two entry sets of a creative tab's contents event (its parentEntries and searchEntries fields, polytone's
 * accessors): views of NeoForge 20.6's one map of the stacks and their visibility. A removal (removeIf) takes the stack
 * out of that tab view (the other keeps it). Loaded only by mods that name NeoForge 21's set (the pack carries it).
 */
public final class TabEntrySets {
    private TabEntrySets() {
    }

    public static InsertableLinkedOpenCustomHashSet<ItemStack> parentEntries(BuildCreativeModeTabContentsEvent event) {
        return new View(event, true);
    }

    public static InsertableLinkedOpenCustomHashSet<ItemStack> searchEntries(BuildCreativeModeTabContentsEvent event) {
        return new View(event, false);
    }

    static final class View extends InsertableLinkedOpenCustomHashSet<ItemStack> {
        private final transient BuildCreativeModeTabContentsEvent event;
        private final boolean parent;

        View(BuildCreativeModeTabContentsEvent event, boolean parent) {
            super(ItemStackLinkedSet.TYPE_AND_TAG);
            this.event = event;
            this.parent = parent;
            for (Map.Entry<ItemStack, CreativeModeTab.TabVisibility> e : event.getEntries()) {
                if (this.in(e.getValue())) {
                    super.add(e.getKey());
                }
            }
        }

        private boolean in(CreativeModeTab.TabVisibility visibility) {
            return this.parent ? visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY : visibility != CreativeModeTab.TabVisibility.PARENT_TAB_ONLY;
        }

        @Override
        public boolean removeIf(Predicate<? super ItemStack> filter) {
            boolean removed = super.removeIf(filter);
            for (Iterator<Map.Entry<ItemStack, CreativeModeTab.TabVisibility>> it = this.event.getEntries().iterator(); it.hasNext();) {
                Map.Entry<ItemStack, CreativeModeTab.TabVisibility> e = it.next();
                if (!this.in(e.getValue()) || !filter.test(e.getKey())) {
                    continue;
                }
                removed = true;
                if (e.getValue() == CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS) {
                    // (the other tab view keeps it)
                    e.setValue(this.parent ? CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY : CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                } else {
                    it.remove();
                }
            }
            return removed;
        }
    }
}
