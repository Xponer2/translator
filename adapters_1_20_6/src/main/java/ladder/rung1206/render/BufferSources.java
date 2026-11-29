/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import java.util.Map;

import com.mojang.blaze3d.vertex.BufferBuilder;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** 1.20.6's immediateWithBuffers of builders as 1.21 makes a buffer source (MultiBufferSourceImmediateMixin) */
public final class BufferSources {
    private BufferSources() {
    }

    /**
     * 1.20.6's {@code MultiBufferSource.immediateWithBuffers(fixed, shared)}: when the pack carries the byte buffers, 1.21's
     * of the builders' byte buffers (the method a mod may overwrite: ImmediatelyFast's batching source); else 1.20.6's own
     * (no carried class on the vanilla path)
     */
    public static MultiBufferSource.BufferSource immediateWithBuffers(Map<RenderType, BufferBuilder> fixed, BufferBuilder shared) {
        if (ByteBuffers.carried()) {
            return AddedMultiBufferSource.immediateWithBuffers(new ByteBuffers.FixedBuffers(fixed), ByteBuffers.bytes(shared));
        }
        return new MultiBufferSource.BufferSource(shared, fixed);
    }
}
