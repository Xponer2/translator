/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

import com.mojang.blaze3d.vertex.PoseStack;

import ladder.rung1206.provided.map.IMapDecorationRenderer;
import ladder.rung1206.provided.map.RegisterMapDecorationRenderersEvent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.MapDecorationTextureManager;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.fml.ModLoader;

/**
 * NeoForge 21's MapDecorationRendererManager on 20.6: the renderers the mods register when the client's hooks start, and a
 * map's decorations with those of a registered type drawn by their renderer (MapRendererDecorationsMixin), the others left
 * to 20.6's drawing.
 */
public final class MapDecorationRenderers {
    private static final Map<MapDecorationType, IMapDecorationRenderer> RENDERERS = new IdentityHashMap<>();
    private static boolean initialized;

    private MapDecorationRenderers() {
    }

    /** NeoForge 21's init: the registration event on the mod buses (once) */
    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ModLoader.postEvent(new RegisterMapDecorationRenderersEvent(RENDERERS));
    }

    /**
     * the decorations 20.6 draws itself: the ones a registered renderer draws (NeoForge 21's MapDecorationRendererManager.render)
     * are drawn here as the iteration passes them, and left out
     */
    public static Iterable<MapDecoration> vanillaDecorations(Iterable<MapDecoration> all, PoseStack poseStack, MultiBufferSource buffers,
            MapItemSavedData data, MapDecorationTextureManager textures, boolean inItemFrame, int packedLight) {
        if (RENDERERS.isEmpty()) {
            return all;
        }
        return () -> new Iterator<>() {
            private final Iterator<MapDecoration> source = all.iterator();
            private MapDecoration next;
            private int index;

            @Override
            public boolean hasNext() {
                while (this.next == null && this.source.hasNext()) {
                    MapDecoration decoration = this.source.next();
                    if (inItemFrame && !decoration.renderOnFrame()) {
                        this.next = decoration;
                        break;
                    }
                    IMapDecorationRenderer renderer = RENDERERS.get(decoration.type().value());
                    if (renderer != null && renderer.render(decoration, poseStack, buffers, data, textures, inItemFrame, packedLight, this.index)) {
                        this.index++;
                        continue;
                    }
                    this.index++;
                    this.next = decoration;
                }
                return this.next != null;
            }

            @Override
            public MapDecoration next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                MapDecoration out = this.next;
                this.next = null;
                return out;
            }
        };
    }
}
