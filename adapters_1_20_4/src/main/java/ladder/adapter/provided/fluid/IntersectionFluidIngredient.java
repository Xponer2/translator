/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.List;
import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.neoforge.fluids.FluidStack;

/** NeoForge 21's {@code IntersectionFluidIngredient} (a P row): all of its children */
public class IntersectionFluidIngredient extends FluidIngredient {
    public static final MapCodec<IntersectionFluidIngredient> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            FluidIngredient.CODEC_NON_EMPTY.listOf().fieldOf("children").forGetter(IntersectionFluidIngredient::children)).apply(i, IntersectionFluidIngredient::new));

    private final List<FluidIngredient> children;

    public IntersectionFluidIngredient(List<? extends FluidIngredient> children) {
        if (children.isEmpty()) {
            throw new IllegalArgumentException("an intersection of no fluid ingredients");
        }
        this.children = List.copyOf(children);
    }

    public static FluidIngredient of(FluidIngredient... children) {
        return children.length == 1 ? children[0] : new IntersectionFluidIngredient(List.of(children));
    }

    public List<FluidIngredient> children() {
        return this.children;
    }

    @Override
    public boolean test(FluidStack stack) {
        return this.children.stream().allMatch(c -> c.test(stack));
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return Stream.of(this.children.get(0).getStacks()).filter(this::test);
    }

    @Override
    public boolean isSimple() {
        return this.children.stream().allMatch(FluidIngredient::isSimple);
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.INTERSECTION;
    }
}
