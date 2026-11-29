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

/** NeoForge 21's {@code Waxable} data map value (a P row): the block a block waxes into. */
public record Waxable(Block waxed) {
    public static final Codec<Waxable> WAXABLE_CODEC = BuiltInRegistries.BLOCK.byNameCodec().xmap(Waxable::new, Waxable::waxed);
    public static final Codec<Waxable> CODEC = Codec.withAlternative(
            RecordCodecBuilder.create(in -> in.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("waxed").forGetter(Waxable::waxed)).apply(in, Waxable::new)),
            WAXABLE_CODEC);
}
