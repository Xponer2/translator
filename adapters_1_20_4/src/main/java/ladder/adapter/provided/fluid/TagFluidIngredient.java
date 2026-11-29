/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/** NeoForge 21's {@code TagFluidIngredient} (a P row): the fluids of a tag */
public class TagFluidIngredient extends FluidIngredient {
    public static final MapCodec<TagFluidIngredient> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            TagKey.codec(Registries.FLUID).fieldOf("tag").forGetter(TagFluidIngredient::tag)).apply(i, TagFluidIngredient::new));

    private final TagKey<Fluid> tag;

    public TagFluidIngredient(TagKey<Fluid> tag) {
        this.tag = tag;
    }

    public TagKey<Fluid> tag() {
        return this.tag;
    }

    @Override
    public boolean test(FluidStack stack) {
        return !stack.isEmpty() && stack.is(this.tag);
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return StreamSupport.stream(BuiltInRegistries.FLUID.getTagOrEmpty(this.tag).spliterator(), false).map(h -> new FluidStack(h, 1000));
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.TAG;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TagFluidIngredient other && other.tag.equals(this.tag);
    }

    @Override
    public int hashCode() {
        return this.tag.hashCode();
    }
}
