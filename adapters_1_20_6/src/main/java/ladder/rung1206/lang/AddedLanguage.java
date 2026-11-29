/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.lang;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import ladder.rung1206.shape.AddedTo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.GsonHelper;

/**
 * The template of NeoForge 21's {@code Language.loadFromJson(input, strings, components)}, which an add-static shape patch
 * gives 1.20.6's Language: a translation that is a JSON array is a component (its text a string translation too). Its
 * fields are Language's own (the patch makes the references Language's).
 */
@AddedTo("net/minecraft/locale/Language")
public final class AddedLanguage {
    private static final Gson GSON = new Gson();
    private static final Pattern UNSUPPORTED_FORMAT_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d.]*[df]");

    private AddedLanguage() {
    }

    public static void loadFromJson(InputStream input, BiConsumer<String, String> strings, BiConsumer<String, Component> components) {
        JsonObject json = GSON.fromJson(new InputStreamReader(input, StandardCharsets.UTF_8), JsonObject.class);
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            if (entry.getValue().isJsonArray()) {
                Component component = LanguageComponents.parse(entry.getKey(), entry.getValue());
                strings.accept(entry.getKey(), component.getString());
                components.accept(entry.getKey(), component);
                continue;
            }
            String s = UNSUPPORTED_FORMAT_PATTERN.matcher(GsonHelper.convertToString(entry.getValue(), entry.getKey())).replaceAll("%$1s");
            strings.accept(entry.getKey(), s);
        }
    }
}
