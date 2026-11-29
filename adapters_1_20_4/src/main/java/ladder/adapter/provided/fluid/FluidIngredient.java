/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * NeoForge 21's {@code FluidIngredient} (a P row) on NeoForge 20.4, which has no fluid ingredients: a test of fluid stacks
 * by fluid, tag or a combination, read from data as 21 reads it ({@code {"type": ...}} of a registered type, or the
 * typeless {@code {"fluid": ...}} and {@code {"tag": ...}}, or a list of them).
 */
public abstract class FluidIngredient implements Predicate<FluidStack> {
    /** a non-empty ingredient as a map: its type's fields by "type", or a single fluid's or a tag's fields without one */
    public static final MapCodec<FluidIngredient> MAP_CODEC_NONEMPTY = new MapCodec<>() {
        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of("type", "fluid", "tag").map(ops::createString);
        }

        @Override
        public <T> DataResult<FluidIngredient> decode(DynamicOps<T> ops, MapLike<T> input) {
            T type = input.get("type");
            if (type != null) {
                return ResourceCodecs.TYPE.parse(ops, type).flatMap(t -> t.codec().decode(ops, input).map(i -> (FluidIngredient) i));
            }
            if (input.get("fluid") != null) {
                return SingleFluidIngredient.MAP_CODEC.decode(ops, input).map(i -> (FluidIngredient) i);
            }
            if (input.get("tag") != null) {
                return TagFluidIngredient.MAP_CODEC.decode(ops, input).map(i -> (FluidIngredient) i);
            }
            return DataResult.error(() -> "a fluid ingredient has no type, fluid or tag: " + input);
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public <T> RecordBuilder<T> encode(FluidIngredient input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            FluidIngredientType type = input.getType();
            if (input instanceof SingleFluidIngredient || input instanceof TagFluidIngredient) {
                // (as 21 writes the simple ones: no type)
                return type.codec().encode(input, ops, prefix);
            }
            return type.codec().encode(input, ops, prefix.add("type", ResourceCodecs.TYPE.encodeStart(ops, type)));
        }
    };

    /** a non-empty ingredient: a map, or a list of them (a compound) */
    public static final Codec<FluidIngredient> CODEC_NON_EMPTY = Codec.either(MAP_CODEC_NONEMPTY.codec(),
            net.minecraft.util.ExtraCodecs.lazyInitializedCodec(() -> MAP_CODEC_NONEMPTY.codec().listOf())).xmap(
                    e -> e.map(i -> i, list -> list.size() == 1 ? list.get(0) : CompoundFluidIngredient.of(list.toArray(FluidIngredient[]::new))),
                    i -> i instanceof CompoundFluidIngredient c ? com.mojang.datafixers.util.Either.right(c.children())
                            : com.mojang.datafixers.util.Either.left(i));

    /** an ingredient, an empty list the empty one */
    public static final Codec<FluidIngredient> CODEC = Codec.either(CODEC_NON_EMPTY, Codec.EMPTY.codec()).xmap(
            e -> e.map(i -> i, u -> EmptyFluidIngredient.INSTANCE),
            i -> i.isEmpty() ? com.mojang.datafixers.util.Either.right(com.mojang.datafixers.util.Unit.INSTANCE) : com.mojang.datafixers.util.Either.left(i));

    private FluidStack[] stacks;

    public abstract boolean test(FluidStack stack);

    protected abstract Stream<FluidStack> generateStacks();

    public abstract boolean isSimple();

    public abstract FluidIngredientType<?> getType();

    /** the stacks that match (1000 mB each), made once */
    public final FluidStack[] getStacks() {
        if (this.stacks == null) {
            this.stacks = this.generateStacks().toArray(FluidStack[]::new);
        }
        return this.stacks;
    }

    public final boolean hasNoFluids() {
        return this.getStacks().length == 0;
    }

    public boolean isEmpty() {
        return this == EmptyFluidIngredient.INSTANCE;
    }

    public static FluidIngredient empty() {
        return EmptyFluidIngredient.INSTANCE;
    }

    public static FluidIngredient of() {
        return empty();
    }

    public static FluidIngredient of(Fluid... fluids) {
        return of(Arrays.stream(fluids).map(f -> new FluidStack(f, 1000)).toArray(FluidStack[]::new));
    }

    public static FluidIngredient of(FluidStack... stacks) {
        List<FluidIngredient> singles = Arrays.stream(stacks).filter(s -> !s.isEmpty()).map(s -> single(s.getFluidHolder())).toList();
        return singles.isEmpty() ? empty() : singles.size() == 1 ? singles.get(0) : CompoundFluidIngredient.of(singles.toArray(FluidIngredient[]::new));
    }

    public static FluidIngredient single(Fluid fluid) {
        return single(fluid.builtInRegistryHolder());
    }

    public static FluidIngredient single(FluidStack stack) {
        return single(stack.getFluidHolder());
    }

    public static FluidIngredient single(Holder<Fluid> fluid) {
        return new SingleFluidIngredient(fluid);
    }

    public static FluidIngredient tag(TagKey<Fluid> tag) {
        return new TagFluidIngredient(tag);
    }
}
