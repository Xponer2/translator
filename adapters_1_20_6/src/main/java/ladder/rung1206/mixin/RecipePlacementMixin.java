/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * 1.21's {@code RecipeBookMenu.beginPlacingRecipe()} and {@code finishPlacingRecipe(recipe)} on 1.20.6 (added to the
 * class, empty as 1.21's): a mod's menu overrides them; 1.20.6's handlePlacement calls them around the placement, as
 * 1.21's does.
 */
@Mixin(value = RecipeBookMenu.class, priority = 500)
abstract class RecipePlacementMixin extends AbstractContainerMenu {
    RecipePlacementMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    protected void beginPlacingRecipe() {
    }

    protected void finishPlacingRecipe(RecipeHolder<?> recipe) {
    }

    /**
     * @author ladder
     * @reason 1.21's shape of a recipe placement (its hooks around 1.20.6's placement)
     */
    @Overwrite
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void handlePlacement(boolean placeAll, RecipeHolder<?> recipe, ServerPlayer player) {
        this.beginPlacingRecipe();
        try {
            new ServerPlaceRecipe((RecipeBookMenu) (Object) this).recipeClicked(player, (RecipeHolder) recipe, placeAll);
        } finally {
            this.finishPlacingRecipe(recipe);
        }
    }
}
