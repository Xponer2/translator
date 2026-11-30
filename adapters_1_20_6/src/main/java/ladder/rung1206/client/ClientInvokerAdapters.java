/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.client;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import ladder.rung1206.bridge.Conversions;
import ladder.rung1206.provided.MeshData;

/**
 * 1.21's client members that mods reach through their mixins' invokers and accessors (X and F rows), made of 1.20.6's.
 */
public final class ClientInvokerAdapters {
    private ClientInvokerAdapters() {
    }

    /** 1.21's {@code LevelRenderer.buildClouds(tesselator, x, y, z, color)}: 1.20.6's into the tesselator's builder */
    public static MeshData buildClouds(LevelRenderer renderer, Tesselator tesselator, double x, double y, double z, Vec3 color) {
        return Conversions.meshData(renderer.buildClouds(tesselator.getBuilder(), x, y, z, color));
    }

    /** 1.21's {@code ModelPart.compile(pose, consumer, light, overlay, color)}: 1.20.6's of the colour's floats */
    public static void compile(ModelPart part, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
        part.compile(pose, consumer, light, overlay, (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F,
                (color >>> 24) / 255.0F);
    }

    /** 1.21's {@code LevelRenderer.playingJukeboxSongs}: 1.20.6's playing records, the same map */
    public static Map<BlockPos, SoundInstance> playingJukeboxSongs(LevelRenderer renderer) {
        return renderer.playingRecords;
    }

    private static final Map<Checkbox, MultiLineTextWidget> TEXT_WIDGETS = new WeakHashMap<>();

    /**
     * 1.21's {@code Checkbox.textWidget} (owo's accessor): 1.20.6's checkbox draws its message itself, so the widget is
     * one of its own per checkbox (what a mod sets on it, the width, a new message, isn't drawn)
     */
    public static synchronized MultiLineTextWidget textWidget(Checkbox checkbox) {
        return TEXT_WIDGETS.computeIfAbsent(checkbox, c -> new MultiLineTextWidget(c.getMessage(), Minecraft.getInstance().font));
    }
}
