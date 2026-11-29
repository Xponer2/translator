/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Empty: the classes the shape patches edit (shape-patches.tsv; ShapePlugin edits them in this mixin's pre-apply). The
 * converter checks that every patched class is listed here.
 */
@Mixin(targets = {"net.minecraft.world.item.enchantment.EnchantmentHelper", "net.minecraft.locale.Language", "net.minecraft.world.item.HoneycombItem",
        "net.minecraft.world.entity.player.Player",
        "net.minecraft.server.level.ServerPlayer",
        "net.minecraft.world.level.chunk.status.ChunkStatusTasks"}, priority = 1)
abstract class ShapeTargetsMixin {
}
