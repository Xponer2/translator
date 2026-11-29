/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.lang;

import java.util.function.BiConsumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

/**
 * NeoForge 21's component translations on 20.6: a language's component of a key (null: none), the parse of a translation
 * that is a component. The adapters' mixins give Language getComponent (none), ClientLanguage its components (read with
 * its strings) and TranslatableContents their use.
 */
public final class LanguageComponents {
    /** a component sink that keeps nothing (20.6's two-value loadFromJson) */
    public static final BiConsumer<String, Component> NONE = (key, value) -> {
    };

    private LanguageComponents() {
    }

    /** NeoForge 21's {@code Language.getComponent(key)} of a language (the adapters' mixins give it the method) */
    public static Component component(Language language, String key) {
        return ((Source) language).getComponent(key);
    }

    /** a translation that is a component, as NeoForge 21 reads it */
    public static Component parse(String key, JsonElement json) {
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json)
                .getOrThrow(message -> new JsonParseException("Error parsing translation for " + key + ": " + message));
    }

    /** NeoForge 21's getComponent of a language (LanguageMixin) */
    public interface Source {
        Component getComponent(String key);
    }

    /** a client language's components (ClientLanguageMixin) */
    public interface Components {
        void ladder$setComponents(java.util.Map<String, Component> components);
    }
}
