/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * NeoForge 21's {@code DataComponentFluidIngredient} (a P row): fluids of a set whose data has the given components. 20.4's
 * fluid stacks have no components (their data is a tag): the components are kept as read, and a stack matches by its
 * fluid when none are given, never when some are (its data can't be compared with them).
 */
public class DataComponentFluidIngredient extends FluidIngredient {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("ladder");
    private static boolean told;

    public static final MapCodec<DataComponentFluidIngredient> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryCodecs.homogeneousList(Registries.FLUID).fieldOf("fluids").forGetter(DataComponentFluidIngredient::fluids),
            Codec.PASSTHROUGH.optionalFieldOf("components", new Dynamic<>(JsonOps.INSTANCE, new com.google.gson.JsonObject()))
                    .forGetter(DataComponentFluidIngredient::components),
            Codec.BOOL.optionalFieldOf("strict", false).forGetter(DataComponentFluidIngredient::isStrict)).apply(i, DataComponentFluidIngredient::new));

    private final HolderSet<Fluid> fluids;
    private final Dynamic<?> components;
    private final boolean strict;

    public DataComponentFluidIngredient(HolderSet<Fluid> fluids, Dynamic<?> components, boolean strict) {
        this.fluids = fluids;
        this.components = components;
        this.strict = strict;
    }

    public HolderSet<Fluid> fluids() {
        return this.fluids;
    }

    public Dynamic<?> components() {
        return this.components;
    }

    public boolean isStrict() {
        return this.strict;
    }

    private boolean noComponents() {
        return this.components.getMapValues().result().map(java.util.Map::isEmpty).orElse(true);
    }

    @Override
    public boolean test(FluidStack stack) {
        if (stack.isEmpty() || !stack.is(this.fluids)) {
            return false;
        }
        if (this.noComponents()) {
            return !this.strict || !stack.hasTag();
        }
        if (!told) {
            told = true;
            LOGGER.warn("a fluid ingredient of data components matches no fluid stack on 20.4 (its stacks have no components to compare)");
        }
        return false;
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return StreamSupport.stream(this.fluids.spliterator(), false).map(h -> new FluidStack(h, 1000));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.COMPONENTS;
    }
}
