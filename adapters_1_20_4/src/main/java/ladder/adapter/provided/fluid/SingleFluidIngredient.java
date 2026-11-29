/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/** NeoForge 21's {@code SingleFluidIngredient} (a P row): one fluid, any amount, any data */
public class SingleFluidIngredient extends FluidIngredient {
    public static final MapCodec<SingleFluidIngredient> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid").forGetter(SingleFluidIngredient::fluid)).apply(i, SingleFluidIngredient::new));

    private final Holder<Fluid> fluid;

    public SingleFluidIngredient(Holder<Fluid> fluid) {
        this.fluid = fluid;
    }

    public Holder<Fluid> fluid() {
        return this.fluid;
    }

    @Override
    public boolean test(FluidStack stack) {
        return !stack.isEmpty() && stack.is(this.fluid);
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return Stream.of(new FluidStack(this.fluid, 1000));
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.SINGLE;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof SingleFluidIngredient other && other.fluid.value() == this.fluid.value();
    }

    @Override
    public int hashCode() {
        return this.fluid.value().hashCode();
    }
}
