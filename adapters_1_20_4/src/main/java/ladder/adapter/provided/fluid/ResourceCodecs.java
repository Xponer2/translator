/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import com.mojang.serialization.Codec;

/** the codec of a fluid ingredient type by its registered name (FluidIngredientTypes' registry) */
final class ResourceCodecs {
    static final Codec<FluidIngredientType<?>> TYPE = net.minecraft.util.ExtraCodecs.lazyInitializedCodec(() -> FluidIngredientTypes.registry().byNameCodec());

    private ResourceCodecs() {
    }
}
