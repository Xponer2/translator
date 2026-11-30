/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import java.util.List;
import java.util.Map;

import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * The template of 1.21's block state loading in ModelBakery's constructor (an inline-call shape patch; a replace-call
 * patch makes 1.20.6's loop over the blocks call it): when the pack carries 1.21's BlockStateModelLoader, it loads them
 * (its loadAllBlockStates call in the constructor, where modernfix and fabric's model loading aim; the mods' mixins into
 * the loader apply), else 1.20.6's own loop.
 */
public final class BlockStateShape {
    private BlockStateShape() {
    }

    public static void ladder$loadBlocks(ModelBakery bakery, Map<ResourceLocation, List<ModelBakery.LoadedJson>> blockStates, ProfilerFiller profiler,
            BlockColors colors) {
        if (BlockStateLoaders.carried()) {
            // (the loader a local, as 1.21's constructor has it: fabric's model loading takes it at the call)
            ladder.carried_1_20_6.net.minecraft.client.resources.model.BlockStateModelLoader loader = BlockStateLoaders.Carried.create(bakery,
                    blockStates, profiler, colors);
            loader.loadAllBlockStates();
        } else {
            BlockStateLoaders.vanillaBlocks(bakery);
        }
    }
}
