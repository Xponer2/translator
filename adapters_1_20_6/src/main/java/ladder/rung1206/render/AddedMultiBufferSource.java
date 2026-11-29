/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import java.util.SequencedMap;

import ladder.carried_1_20_6.com.mojang.blaze3d.vertex.ByteBufferBuilder;
import ladder.rung1206.shape.AddedTo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * The template of 1.21's static {@code MultiBufferSource.immediateWithBuffers(fixed, shared)} of byte buffers, which an
 * add-static shape patch gives 1.20.6's interface (ImmediatelyFast overwrites it); 1.20.6's own immediateWithBuffers of
 * builders calls it when the pack carries the byte buffers (MultiBufferSourceImmediateMixin), as 1.21's game does.
 */
@AddedTo("net/minecraft/client/renderer/MultiBufferSource")
public interface AddedMultiBufferSource {
    static MultiBufferSource.BufferSource immediateWithBuffers(SequencedMap<RenderType, ByteBufferBuilder> fixed, ByteBufferBuilder shared) {
        return ByteBuffers.sourceOf(fixed, shared);
    }
}
