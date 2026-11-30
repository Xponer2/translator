/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * A vertex consumer that takes nothing: what a 1.21 mod's wrap of a vertex call gives 1.20.6's code when the wrap gave
 * nothing (null). 1.21 has no endVertex (a vertex ends by the next one), so a mod may skip a whole vertex chain and
 * give null; 1.20.6's code ends the vertex on the value it got (orNone).
 */
public final class NoVertex implements VertexConsumer {
    public static final NoVertex INSTANCE = new NoVertex();

    private NoVertex() {
    }

    /**
     * the value a 1.21 mod's wrap of a vertex call gives 1.20.6's code (the converter's, on each return of the handler):
     * nothing (null) is a consumer that takes nothing, as 1.20.6 ends the vertex on it (1.21 ends it by the next one).
     * Here, not in Conversions: a client class (the server never loads VertexConsumer).
     */
    public static VertexConsumer orNone(VertexConsumer value) {
        return value != null ? value : INSTANCE;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        return this;
    }

    @Override
    public void endVertex() {
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
    }

    @Override
    public void unsetDefaultColor() {
    }
}
