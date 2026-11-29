/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/** NeoForge 21's {@code Oxidizable} data map value (a P row): the block a block oxidizes into. */
public record Oxidizable(Block nextOxidationStage) {
    public static final Codec<Oxidizable> OXIDIZABLE_CODEC = BuiltInRegistries.BLOCK.byNameCodec().xmap(Oxidizable::new, Oxidizable::nextOxidationStage);
    public static final Codec<Oxidizable> CODEC = Codec.withAlternative(
            RecordCodecBuilder.create(in -> in.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("next_oxidation_stage").forGetter(Oxidizable::nextOxidationStage))
                    .apply(in, Oxidizable::new)),
            OXIDIZABLE_CODEC);
}
