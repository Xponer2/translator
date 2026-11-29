/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;

import ladder.rung1206.lang.AddedLanguage;
import ladder.rung1206.lang.LanguageComponents;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * NeoForge 21's component translations of a client language: loadFrom in 21's shape (the strings and the components read
 * together, each map copied: the mods' points, moonlight's), the components kept and given by getComponent.
 */
@Mixin(value = ClientLanguage.class, priority = 500)
abstract class ClientLanguageMixin implements LanguageComponents.Components {
    @Shadow
    @Final
    private static Logger LOGGER;

    /** NeoForge 21's component translations */
    private Map<String, Component> componentStorage = ImmutableMap.of();

    /**
     * @author ladder
     * @reason NeoForge 21's shape of loading a client language (strings and components)
     */
    @Overwrite
    public static ClientLanguage loadFrom(ResourceManager resources, List<String> languages, boolean defaultRightToLeft) {
        Map<String, String> map = Maps.newHashMap();
        Map<String, Component> componentMap = Maps.newHashMap();
        for (String language : languages) {
            String path = String.format(Locale.ROOT, "lang/%s.json", language);
            map.putAll(net.neoforged.fml.i18n.I18nManager.loadTranslations(language));
            for (String namespace : resources.getNamespaces()) {
                try {
                    ResourceLocation location = new ResourceLocation(namespace, path);
                    appendFrom(language, resources.getResourceStack(location), map, componentMap);
                } catch (Exception exception) {
                    LOGGER.warn("Skipped language file: {}:{} ({})", namespace, path, exception.toString());
                }
            }
        }
        ClientLanguage loaded = new ClientLanguage(ImmutableMap.copyOf(map), defaultRightToLeft);
        ((LanguageComponents.Components) loaded).ladder$setComponents(ImmutableMap.copyOf(componentMap));
        return loaded;
    }

    /** NeoForge 21's appendFrom of strings and components */
    private static void appendFrom(String language, List<Resource> resources, Map<String, String> strings, Map<String, Component> components) {
        for (Resource resource : resources) {
            try (InputStream input = resource.open()) {
                AddedLanguage.loadFromJson(input, strings::put, components::put);
            } catch (IOException exception) {
                LOGGER.warn("Failed to load translations for {} from pack {}", language, resource.sourcePackId(), exception);
            }
        }
    }

    @Override
    public void ladder$setComponents(Map<String, Component> components) {
        this.componentStorage = components;
    }

    /** NeoForge 21's {@code getComponent(key)}: the language's component translation of the key */
    public Component getComponent(String key) {
        return this.componentStorage.get(key);
    }
}
