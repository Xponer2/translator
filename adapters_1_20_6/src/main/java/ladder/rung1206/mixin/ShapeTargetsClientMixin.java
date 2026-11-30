/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Empty: the client classes the shape patches edit (ShapeTargetsMixin's client twin; ShapePlugin edits them in this
 * mixin's pre-apply). The converter checks that every patched class is listed in one of the targets mixins.
 */
@Mixin(targets = {"net.minecraft.client.renderer.GameRenderer", "net.minecraft.client.resources.model.ModelBakery",
        "com.mojang.blaze3d.vertex.BufferBuilder", "com.mojang.blaze3d.vertex.VertexFormatElement",
        "net.minecraft.client.renderer.chunk.RenderRegionCache", "net.minecraft.client.gui.screens.controls.KeyBindsScreen"}, priority = 1)
abstract class ShapeTargetsClientMixin {
}
