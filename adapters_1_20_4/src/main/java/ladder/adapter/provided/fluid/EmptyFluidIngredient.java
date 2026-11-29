/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.fluids.FluidStack;

/** NeoForge 21's {@code EmptyFluidIngredient} (a P row): the empty fluid stack alone */
public class EmptyFluidIngredient extends FluidIngredient {
    public static final EmptyFluidIngredient INSTANCE = new EmptyFluidIngredient();
    public static final MapCodec<EmptyFluidIngredient> MAP_CODEC = MapCodec.unit(INSTANCE);

    private EmptyFluidIngredient() {
    }

    @Override
    public boolean test(FluidStack stack) {
        return stack.isEmpty();
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return Stream.empty();
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.EMPTY;
    }
}
