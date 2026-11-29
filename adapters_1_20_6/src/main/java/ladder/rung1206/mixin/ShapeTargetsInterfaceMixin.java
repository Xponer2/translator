/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Empty: the interfaces the shape patches edit (ShapeTargetsMixin's twin for interfaces; ShapePlugin edits them in this
 * mixin's pre-apply). The converter checks that every patched class is listed in one of the two.
 */
@Mixin(targets = {"net.minecraft.client.renderer.MultiBufferSource"}, priority = 1)
interface ShapeTargetsInterfaceMixin {
}
