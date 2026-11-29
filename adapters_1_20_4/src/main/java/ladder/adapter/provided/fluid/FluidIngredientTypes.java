/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.adapter.provided.fluid;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

/**
 * NeoForge 21's fluid ingredient types on 20.4: their registry ({@code NeoForgeRegistries.FLUID_INGREDIENT_TYPES}, an F
 * row; its key {@code NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES}) and NeoForge's seven (single, tag, components,
 * compound, difference, intersection, empty), and their holders (the NeoForgeMod fields, F rows).
 */
public final class FluidIngredientTypes {
    public static final ResourceKey<Registry<FluidIngredientType<?>>> KEY = ResourceKey.createRegistryKey(new ResourceLocation("neoforge", "fluid_ingredient_type"));
    private static Registry<FluidIngredientType<?>> registry;

    public static final FluidIngredientType<SingleFluidIngredient> SINGLE = new FluidIngredientType<>(SingleFluidIngredient.MAP_CODEC);
    public static final FluidIngredientType<TagFluidIngredient> TAG = new FluidIngredientType<>(TagFluidIngredient.MAP_CODEC);
    public static final FluidIngredientType<DataComponentFluidIngredient> COMPONENTS = new FluidIngredientType<>(DataComponentFluidIngredient.MAP_CODEC);
    public static final FluidIngredientType<CompoundFluidIngredient> COMPOUND = new FluidIngredientType<>(CompoundFluidIngredient.MAP_CODEC);
    public static final FluidIngredientType<DifferenceFluidIngredient> DIFFERENCE = new FluidIngredientType<>(DifferenceFluidIngredient.MAP_CODEC);
    public static final FluidIngredientType<IntersectionFluidIngredient> INTERSECTION = new FluidIngredientType<>(IntersectionFluidIngredient.MAP_CODEC);
    public static final FluidIngredientType<EmptyFluidIngredient> EMPTY = new FluidIngredientType<>(EmptyFluidIngredient.MAP_CODEC);

    private FluidIngredientTypes() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(NewRegistryEvent.class, event -> registry = event.create(new RegistryBuilder<>(KEY)));
        modBus.addListener(RegisterEvent.class, event -> {
            if (!event.getRegistryKey().equals(KEY)) {
                return;
            }
            event.register(KEY, new ResourceLocation("neoforge", "single"), () -> SINGLE);
            event.register(KEY, new ResourceLocation("neoforge", "tag"), () -> TAG);
            event.register(KEY, new ResourceLocation("neoforge", "components"), () -> COMPONENTS);
            event.register(KEY, new ResourceLocation("neoforge", "compound"), () -> COMPOUND);
            event.register(KEY, new ResourceLocation("neoforge", "difference"), () -> DIFFERENCE);
            event.register(KEY, new ResourceLocation("neoforge", "intersection"), () -> INTERSECTION);
            event.register(KEY, new ResourceLocation("neoforge", "empty"), () -> EMPTY);
        });
    }

    /** {@code NeoForgeRegistries.FLUID_INGREDIENT_TYPES} */
    public static Registry<FluidIngredientType<?>> registry() {
        if (registry == null) {
            throw new IllegalStateException("the fluid ingredient type registry is made when the registries are (NewRegistryEvent)");
        }
        return registry;
    }

    /** {@code NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES} */
    public static ResourceKey<Registry<FluidIngredientType<?>>> key() {
        return KEY;
    }
}
