/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;

/**
 * 1.21's {@code Tooltip.splitWithLanguage} on 1.20.6 (added): the language its lines were split in, which a mod's tooltip
 * keeps to split them again when the language changes (puzzleslib's); 20.6's own tooltip doesn't read it.
 */
@Mixin(Tooltip.class)
abstract class TooltipLanguageMixin {
    @Nullable
    public Language splitWithLanguage;
}
