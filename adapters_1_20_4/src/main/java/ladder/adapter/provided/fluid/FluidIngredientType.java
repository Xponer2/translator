/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import com.mojang.serialization.MapCodec;

/**
 * NeoForge 21's {@code FluidIngredientType} (a P row): a kind of fluid ingredient, its map codec (21 also gives a stream
 * codec: 20.4 sends no fluid ingredients, the one given is kept and unused).
 */
public record FluidIngredientType<T extends FluidIngredient>(MapCodec<T> codec, Object streamCodec) {
    public FluidIngredientType(MapCodec<T> codec) {
        this(codec, null);
    }
}
