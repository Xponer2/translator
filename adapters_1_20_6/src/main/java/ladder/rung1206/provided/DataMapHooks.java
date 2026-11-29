/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * NeoForge 21's {@code DataMapHooks} (a P row) and its data maps {@code NeoForgeDataMaps.OXIDIZABLES} and
 * {@code WAXABLES} (F rows) on 1.20.6: a block's next and previous oxidation stage and its waxed and unwaxed block,
 * from the data maps first and 1.20.6's maps after, as NeoForge 21 answers. 1.20.6's WeatheringCopper and HoneycombItem
 * ask these (delegate-static shape patches), so a mod's data and its mixins into these hooks reach the game's copper.
 */
public final class DataMapHooks {
    private DataMapHooks() {
    }

    public static final DataMapType<Block, Oxidizable> OXIDIZABLES = DataMapType.builder(new ResourceLocation("neoforge", "oxidizables"), Registries.BLOCK,
            Oxidizable.CODEC).synced(Oxidizable.OXIDIZABLE_CODEC, false).build();
    public static final DataMapType<Block, Waxable> WAXABLES = DataMapType.builder(new ResourceLocation("neoforge", "waxables"), Registries.BLOCK,
            Waxable.CODEC).synced(Waxable.WAXABLE_CODEC, false).build();

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterDataMapTypesEvent.class, event -> {
            event.register(OXIDIZABLES);
            event.register(WAXABLES);
        });
    }

    public static DataMapType<Block, Oxidizable> oxidizables() {
        return OXIDIZABLES;
    }

    public static DataMapType<Block, Waxable> waxables() {
        return WAXABLES;
    }

    // ---------------------------------------------------------------- the inverse maps (rebuilt when a reload gives new data)

    private static Map<?, ?> oxidizablesSeen;
    private static Map<?, ?> waxablesSeen;
    private static final Map<Block, Block> INVERSE_OXIDIZABLES = new HashMap<>();
    private static final Map<Block, Block> INVERSE_WAXABLES = new HashMap<>();

    private static synchronized Map<Block, Block> inverseOxidizables() {
        Map<?, ?> data = BuiltInRegistries.BLOCK.getDataMap(OXIDIZABLES);
        if (data != oxidizablesSeen) {
            oxidizablesSeen = data;
            INVERSE_OXIDIZABLES.clear();
            BuiltInRegistries.BLOCK.getDataMap(OXIDIZABLES).forEach((key, value) -> INVERSE_OXIDIZABLES.put(value.nextOxidationStage(), BuiltInRegistries.BLOCK.get(key)));
        }
        return INVERSE_OXIDIZABLES;
    }

    private static synchronized Map<Block, Block> inverseWaxables() {
        Map<?, ?> data = BuiltInRegistries.BLOCK.getDataMap(WAXABLES);
        if (data != waxablesSeen) {
            waxablesSeen = data;
            INVERSE_WAXABLES.clear();
            BuiltInRegistries.BLOCK.getDataMap(WAXABLES).forEach((key, value) -> INVERSE_WAXABLES.put(value.waxed(), BuiltInRegistries.BLOCK.get(key)));
        }
        return INVERSE_WAXABLES;
    }

    // ---------------------------------------------------------------- NeoForge 21's hooks

    @Nullable
    @SuppressWarnings("deprecation")
    public static Block getNextOxidizedStage(Block block) {
        Oxidizable oxidizable = block.builtInRegistryHolder().getData(OXIDIZABLES);
        return oxidizable != null ? oxidizable.nextOxidationStage() : WeatheringCopper.NEXT_BY_BLOCK.get().get(block);
    }

    @Nullable
    @SuppressWarnings("deprecation")
    public static Block getPreviousOxidizedStage(Block block) {
        Map<Block, Block> inverse = inverseOxidizables();
        return inverse.containsKey(block) ? inverse.get(block) : WeatheringCopper.PREVIOUS_BY_BLOCK.get().get(block);
    }

    @Nullable
    @SuppressWarnings("deprecation")
    public static Block getBlockWaxed(Block block) {
        Waxable waxable = block.builtInRegistryHolder().getData(WAXABLES);
        return waxable != null ? waxable.waxed() : HoneycombItem.WAXABLES.get().get(block);
    }

    @Nullable
    @SuppressWarnings("deprecation")
    public static Block getBlockUnwaxed(Block block) {
        Map<Block, Block> inverse = inverseWaxables();
        return inverse.containsKey(block) ? inverse.get(block) : HoneycombItem.WAX_OFF_BY_BLOCK.get().get(block);
    }

    // ---------------------------------------------------------------- 1.20.6's copper lookups through them (delegate-static)

    public static Optional<Block> getNext(Block block) {
        return Optional.ofNullable(getNextOxidizedStage(block));
    }

    public static Optional<Block> getPrevious(Block block) {
        return Optional.ofNullable(getPreviousOxidizedStage(block));
    }

    public static Block getFirst(Block block) {
        // (a data pack's chain may come back to a block it passed: the walk stops there)
        java.util.Set<Block> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        seen.add(block);
        Block first = block;
        for (Block previous = getPreviousOxidizedStage(block); previous != null && seen.add(previous); previous = getPreviousOxidizedStage(previous)) {
            first = previous;
        }
        return first;
    }

    public static Optional<BlockState> getWaxed(BlockState state) {
        return Optional.ofNullable(getBlockWaxed(state.getBlock())).map(waxed -> waxed.withPropertiesOf(state));
    }
}
