/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import com.mojang.blaze3d.vertex.BufferBuilder;

import ladder.rung1206.render.BufferSources;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** 1.20.6's immediateWithBuffers of builders goes through 1.21's of byte buffers (BufferSources) */
@Mixin(value = MultiBufferSource.class, priority = 500)
interface MultiBufferSourceImmediateMixin {
    /**
     * @author ladder
     * @reason 1.21 makes its buffer sources by immediateWithBuffers of byte buffers, the method mods overwrite
     */
    @Overwrite
    static MultiBufferSource.BufferSource immediateWithBuffers(Map<RenderType, BufferBuilder> fixed, BufferBuilder shared) {
        return BufferSources.immediateWithBuffers(fixed, shared);
    }
}
