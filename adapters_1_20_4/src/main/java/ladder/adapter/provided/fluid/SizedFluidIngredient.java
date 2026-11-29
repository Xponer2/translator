/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.Arrays;
import java.util.Objects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/** NeoForge 21's {@code SizedFluidIngredient} (a P row): a fluid ingredient and the amount a recipe takes of it */
public final class SizedFluidIngredient {
    /** the ingredient's fields and "amount" side by side (Create's recipes: {"type": ..., "amount": 500, "fluid": ...}) */
    public static final Codec<SizedFluidIngredient> FLAT_CODEC = RecordCodecBuilder.create(i -> i.group(
            FluidIngredient.MAP_CODEC_NONEMPTY.forGetter(SizedFluidIngredient::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("amount", 1000).forGetter(SizedFluidIngredient::amount)).apply(i, SizedFluidIngredient::new));

    /** {"ingredient": ..., "amount": ...} */
    public static final Codec<SizedFluidIngredient> NESTED_CODEC = RecordCodecBuilder.create(i -> i.group(
            FluidIngredient.CODEC_NON_EMPTY.fieldOf("ingredient").forGetter(SizedFluidIngredient::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("amount", 1000).forGetter(SizedFluidIngredient::amount)).apply(i, SizedFluidIngredient::new));

    private final FluidIngredient ingredient;
    private final int amount;
    private FluidStack[] fluids;

    public SizedFluidIngredient(FluidIngredient ingredient, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("a sized fluid ingredient's amount must be positive");
        }
        this.ingredient = ingredient;
        this.amount = amount;
    }

    public static SizedFluidIngredient of(FluidStack stack) {
        return new SizedFluidIngredient(FluidIngredient.single(stack), stack.getAmount());
    }

    public static SizedFluidIngredient of(Fluid fluid, int amount) {
        return new SizedFluidIngredient(FluidIngredient.single(fluid), amount);
    }

    public static SizedFluidIngredient of(TagKey<Fluid> tag, int amount) {
        return new SizedFluidIngredient(FluidIngredient.tag(tag), amount);
    }

    public FluidIngredient ingredient() {
        return this.ingredient;
    }

    public int amount() {
        return this.amount;
    }

    /** its fluid and at least its amount */
    public boolean test(FluidStack stack) {
        return this.ingredient.test(stack) && stack.getAmount() >= this.amount;
    }

    /** the stacks that match, of its amount */
    public FluidStack[] getFluids() {
        if (this.fluids == null) {
            this.fluids = Arrays.stream(this.ingredient.getStacks()).map(s -> s.copyWithAmount(this.amount)).toArray(FluidStack[]::new);
        }
        return this.fluids;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof SizedFluidIngredient other && other.amount == this.amount && other.ingredient.equals(this.ingredient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.ingredient, this.amount);
    }

    @Override
    public String toString() {
        return this.amount + "x " + this.ingredient;
    }
}
