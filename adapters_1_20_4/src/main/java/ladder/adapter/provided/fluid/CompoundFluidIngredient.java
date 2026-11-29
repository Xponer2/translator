/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.List;
import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.fluids.FluidStack;

/** NeoForge 21's {@code CompoundFluidIngredient} (a P row): any of its children */
public class CompoundFluidIngredient extends FluidIngredient {
    public static final MapCodec<CompoundFluidIngredient> MAP_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(i -> i.group(
            FluidIngredient.CODEC_NON_EMPTY.listOf().fieldOf("children").forGetter(CompoundFluidIngredient::children)).apply(i, CompoundFluidIngredient::new));

    private final List<FluidIngredient> children;

    public CompoundFluidIngredient(List<? extends FluidIngredient> children) {
        this.children = List.copyOf(children);
    }

    public static FluidIngredient of(FluidIngredient... children) {
        return children.length == 0 ? empty() : children.length == 1 ? children[0] : new CompoundFluidIngredient(List.of(children));
    }

    public List<FluidIngredient> children() {
        return this.children;
    }

    @Override
    public boolean test(FluidStack stack) {
        return this.children.stream().anyMatch(c -> c.test(stack));
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return this.children.stream().flatMap(c -> Stream.of(c.getStacks()));
    }

    @Override
    public boolean isSimple() {
        return this.children.stream().allMatch(FluidIngredient::isSimple);
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.COMPOUND;
    }
}
