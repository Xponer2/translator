/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided.map;

import java.util.Locale;
import java.util.Map;

import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** NeoForge 21's {@code RegisterMapDecorationRenderersEvent} (a P row): a mod's renderers of map decoration types */
public final class RegisterMapDecorationRenderersEvent extends Event implements IModBusEvent {
    private final Map<MapDecorationType, IMapDecorationRenderer> renderers;

    public RegisterMapDecorationRenderersEvent(Map<MapDecorationType, IMapDecorationRenderer> renderers) {
        this.renderers = renderers;
    }

    public void register(MapDecorationType type, IMapDecorationRenderer renderer) {
        IMapDecorationRenderer old = this.renderers.put(type, renderer);
        if (old != null) {
            throw new IllegalStateException(String.format(Locale.ROOT, "Duplicate renderer registration for %s (old: %s, new: %s)", type, old, renderer));
        }
    }
}
