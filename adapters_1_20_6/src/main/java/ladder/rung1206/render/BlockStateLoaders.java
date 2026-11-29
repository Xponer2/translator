/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.20.6's and 1.21's loading of the block states' models (BlockStateShape): 1.21's BlockStateModelLoader when the pack
 * carries it (Carried, touched only then: no carried class on the vanilla path), its models the bakery's top-level ones
 * as 1.21's registerModelAndLoadDependencies makes them; else 1.20.6's own loop.
 */
public final class BlockStateLoaders {
    private static volatile Boolean carried;

    private BlockStateLoaders() {
    }

    /** whether the pack carries 1.21's BlockStateModelLoader (a mod names it) */
    public static boolean carried() {
        Boolean known = carried;
        if (known == null) {
            try {
                Class.forName("ladder.carried_1_20_6.net.minecraft.client.resources.model.BlockStateModelLoader", false,
                        BlockStateLoaders.class.getClassLoader());
                known = true;
            } catch (ClassNotFoundException | LinkageError e) {
                known = false;
            }
            carried = known;
        }
        return known;
    }

    /** 1.20.6's loop: each block's states as top-level models */
    public static void vanillaBlocks(ModelBakery bakery) {
        for (Block block : BuiltInRegistries.BLOCK) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                bakery.loadTopLevel(BlockModelShaper.stateToModelLocation(state));
            }
        }
    }

    /** a model 1.21's loader found: the bakery's top-level model of the location */
    static void discovered(ModelBakery bakery, ModelResourceLocation location, UnbakedModel model) {
        bakery.unbakedCache.put(location, model);
        bakery.topLevelModels.put(location, model);
    }

    /** the carried loader's side (its class touched only here) */
    public static final class Carried {
        private Carried() {
        }

        /** 1.21's loader over 1.20.6's block state files (their jsons as 1.21's LoadedJson), the bakery's missing model */
        public static ladder.carried_1_20_6.net.minecraft.client.resources.model.BlockStateModelLoader create(ModelBakery bakery,
                Map<ResourceLocation, List<ModelBakery.LoadedJson>> blockStates, ProfilerFiller profiler, BlockColors colors) {
            Map<ResourceLocation, List<ladder.carried_1_20_6.net.minecraft.client.resources.model.BlockStateModelLoader.LoadedJson>> files = new HashMap<>();
            for (Map.Entry<ResourceLocation, List<ModelBakery.LoadedJson>> e : blockStates.entrySet()) {
                List<ladder.carried_1_20_6.net.minecraft.client.resources.model.BlockStateModelLoader.LoadedJson> jsons = new ArrayList<>();
                for (ModelBakery.LoadedJson json : e.getValue()) {
                    jsons.add(new ladder.carried_1_20_6.net.minecraft.client.resources.model.BlockStateModelLoader.LoadedJson(json.source(), json.data()));
                }
                files.put(e.getKey(), jsons);
            }
            UnbakedModel missing = bakery.getModel(ModelBakery.MISSING_MODEL_LOCATION);
            return new ladder.carried_1_20_6.net.minecraft.client.resources.model.BlockStateModelLoader(files, profiler, missing, colors,
                    (location, model) -> discovered(bakery, location, model));
        }
    }
}
