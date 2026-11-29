/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.Util;

/**
 * 1.21's {@code Util.OS.getOpenUriArguments(URI)} (owo's overwrite of openUri calls it), 1.20.6's getOpenUrlArguments of
 * a URL: the same name below (its intermediary twin) taking the URI, each system's own arguments of it as a URL.
 */
@Mixin(value = Util.OS.class, priority = 500)
abstract class UtilOsUriMixin {
    @Shadow
    protected abstract String[] getOpenUrlArguments(URL url);

    protected String[] getOpenUrlArguments(URI uri) {
        try {
            return this.getOpenUrlArguments(uri.toURL());
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Couldn't open " + uri, e);
        }
    }
}
