/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.OutlineBufferSource;

/**
 * 1.21's outline generator is a record with its ARGB colour as the field {@code color} (sodium's and embeddium's
 * consumers read it); 1.20.6's keeps the colour as its default one: the field is added, the colour it is made with.
 */
@Mixin(value = OutlineBufferSource.EntityOutlineGenerator.class, priority = 500)
abstract class EntityOutlineGeneratorColorMixin {
    /** 1.21's record component: the outline's ARGB colour */
    private int color;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ladder$color(VertexConsumer delegate, int r, int g, int b, int a, CallbackInfo ci) {
        this.color = (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF;
    }
}
