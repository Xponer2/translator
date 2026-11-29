/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

import java.util.Map;

import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

/** 1.21's {@code Structure.StructureSettings.Builder} (a P row): 1.20.6's settings record, built as 1.21 builds it (its defaults: no spawn overrides, surface structures, no terrain adjustment). */
public class StructureSettingsBuilder {
    private final HolderSet<Biome> biomes;
    private Map<MobCategory, StructureSpawnOverride> spawnOverrides = Map.of();
    private GenerationStep.Decoration step = GenerationStep.Decoration.SURFACE_STRUCTURES;
    private TerrainAdjustment terrainAdaption = TerrainAdjustment.NONE;

    public StructureSettingsBuilder(HolderSet<Biome> biomes) {
        this.biomes = biomes;
    }

    public StructureSettingsBuilder spawnOverrides(Map<MobCategory, StructureSpawnOverride> spawnOverrides) {
        this.spawnOverrides = spawnOverrides;
        return this;
    }

    public StructureSettingsBuilder generationStep(GenerationStep.Decoration step) {
        this.step = step;
        return this;
    }

    public StructureSettingsBuilder terrainAdapation(TerrainAdjustment terrainAdaption) {
        this.terrainAdaption = terrainAdaption;
        return this;
    }

    public Structure.StructureSettings build() {
        return new Structure.StructureSettings(this.biomes, this.spawnOverrides, this.step, this.terrainAdaption);
    }
}
