/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.io.InputStream;
import java.util.function.BiConsumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import ladder.rung1206.lang.AddedLanguage;
import ladder.rung1206.lang.LanguageComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

/**
 * NeoForge 21's component translations on 20.6's Language: getComponent (none, unless the language has them), and
 * 20.6's two-value loadFromJson is the three-value one (a shape patch's, AddedLanguage) without components, as on 21.
 */
@Mixin(value = Language.class, priority = 500)
abstract class LanguageMixin implements LanguageComponents.Source {
    /**
     * @author ladder
     * @reason NeoForge 21: the two-value loadFromJson is the three-value one (the mods' points are there)
     */
    @Overwrite
    public static void loadFromJson(InputStream input, BiConsumer<String, String> strings) {
        AddedLanguage.loadFromJson(input, strings, LanguageComponents.NONE);
    }

    /** NeoForge 21's {@code getComponent(key)}: none (a language with components overrides it) */
    @Override
    public Component getComponent(String key) {
        return null;
    }
}
