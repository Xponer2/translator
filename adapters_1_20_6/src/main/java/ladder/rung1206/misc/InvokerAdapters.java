/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import java.util.List;

import net.minecraft.core.RegistryAccess;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 1.21's members that mods reach through their mixins' invokers and accessors (X and F rows), made of 1.20.6's: the
 * same work under 1.20.6's shape.
 */
public final class InvokerAdapters {
    private InvokerAdapters() {
    }

    /** 1.21's {@code Sheep.createSheepColor(color)}, an ARGB int; 1.20.6's gives the colour's floats */
    public static int createSheepColor(DyeColor color) {
        return SmallAdapters.argb(Sheep.createSheepColor(color));
    }

    /** 1.21's {@code EnchantmentMenu.getEnchantmentList(registries, stack, slot, cost)}; 1.20.6's takes the enabled features */
    public static List<EnchantmentInstance> getEnchantmentList(EnchantmentMenu menu, RegistryAccess registries, ItemStack stack, int slot, int cost) {
        return menu.getEnchantmentList(menu.access.evaluate((level, pos) -> level.enabledFeatures(), FeatureFlags.DEFAULT_FLAGS), stack, slot, cost);
    }

    /** 1.21's {@code BlockLootSubProvider.hasSilkTouch()}; 1.20.6 has the condition as a constant */
    public static LootItemCondition.Builder hasSilkTouch(BlockLootSubProvider provider) {
        return BlockLootSubProvider.HAS_SILK_TOUCH;
    }

    /**
     * 1.21's {@code CraftingMenu.slotChangedCraftingGrid(menu, level, player, grid, result, recipeHint)}: 1.20.6's finds
     * the recipe itself (the hint, the recipe last made, only spares 1.21 a lookup)
     */
    public static void slotChangedCraftingGrid(AbstractContainerMenu menu, Level level, Player player, CraftingContainer grid, ResultContainer result,
            RecipeHolder<?> recipeHint) {
        CraftingMenu.slotChangedCraftingGrid(menu, level, player, grid, result);
    }

    /** 1.21's {@code CreativeModeTab.backgroundTexture} (an accessor's): NeoForge 20.6's background location */
    public static ResourceLocation backgroundTexture(CreativeModeTab tab) {
        return tab.backgroundLocation;
    }

    public static void setBackgroundTexture(CreativeModeTab tab, ResourceLocation texture) {
        tab.backgroundLocation = texture;
    }
}
