/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferVertexConsumer;
import com.mojang.blaze3d.vertex.VertexConsumer;

import ladder.rung1206.render.VertexAdapters;

/**
 * 1.20.6's attribute calls on a builder whose vertex 1.21's protocol began (VertexAdapters keeps it): they go into that
 * vertex, and endVertex() writes it; a new 1.20.6 vertex writes it first. A mod's mixin can make the game's own chain
 * start that way (sodium makes 1.20.6's vertex(pose, x, y, z) 1.21's addVertex; GuiGraphics.fill goes on with
 * color(..).endVertex()). Without a begun vertex the calls are the game's own: the builder's interface defaults, called
 * as such (a handle of the default method: Mixin would turn an interface super call into one of the superclass). Off
 * with iris (ShapePlugin): its lifecycle mixin gives the builder 1.21's protocol, and 1.21's calls go to the builder.
 */
@Mixin(BufferBuilder.class)
abstract class BufferBuilderPendingMixin implements BufferVertexConsumer {
    @Unique
    private static final MethodHandle LADDER$VERTEX = ladder$default("vertex", double.class, double.class, double.class);
    @Unique
    private static final MethodHandle LADDER$UV = ladder$default("uv", float.class, float.class);
    @Unique
    private static final MethodHandle LADDER$OVERLAY = ladder$default("overlayCoords", int.class, int.class);
    @Unique
    private static final MethodHandle LADDER$UV2 = ladder$default("uv2", int.class, int.class);
    @Unique
    private static final MethodHandle LADDER$NORMAL = ladder$default("normal", float.class, float.class, float.class);

    /** BufferVertexConsumer's default method of the name, as the builder's own super call */
    @Unique
    private static MethodHandle ladder$default(String name, Class<?>... parameters) {
        try {
            return MethodHandles.lookup().findSpecial(BufferVertexConsumer.class, name, MethodType.methodType(VertexConsumer.class, parameters),
                    BufferBuilder.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("BufferVertexConsumer." + name, e);
        }
    }

    @Inject(method = "color(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;", at = @At("HEAD"), cancellable = true)
    private void ladder$pendingColor(int r, int g, int b, int a, CallbackInfoReturnable<VertexConsumer> cir) {
        if (VertexAdapters.pendingColor((VertexConsumer) this, r, g, b, a)) {
            cir.setReturnValue((VertexConsumer) this);
        }
    }

    @Inject(method = "endVertex()V", at = @At("HEAD"), cancellable = true)
    private void ladder$pendingEnd(CallbackInfo ci) {
        if (VertexAdapters.pendingEnd((VertexConsumer) this)) {
            ci.cancel();
        }
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        VertexAdapters.endVertex(this);
        try {
            return (VertexConsumer) LADDER$VERTEX.invokeExact((BufferBuilder) (Object) this, x, y, z);
        } catch (Throwable t) {
            throw ladder$rethrow(t);
        }
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        if (VertexAdapters.pendingUv(this, u, v)) {
            return this;
        }
        try {
            return (VertexConsumer) LADDER$UV.invokeExact((BufferBuilder) (Object) this, u, v);
        } catch (Throwable t) {
            throw ladder$rethrow(t);
        }
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        if (VertexAdapters.pendingOverlay(this, u, v)) {
            return this;
        }
        try {
            return (VertexConsumer) LADDER$OVERLAY.invokeExact((BufferBuilder) (Object) this, u, v);
        } catch (Throwable t) {
            throw ladder$rethrow(t);
        }
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        if (VertexAdapters.pendingLight(this, u, v)) {
            return this;
        }
        try {
            return (VertexConsumer) LADDER$UV2.invokeExact((BufferBuilder) (Object) this, u, v);
        } catch (Throwable t) {
            throw ladder$rethrow(t);
        }
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        if (VertexAdapters.pendingNormal(this, x, y, z)) {
            return this;
        }
        try {
            return (VertexConsumer) LADDER$NORMAL.invokeExact((BufferBuilder) (Object) this, x, y, z);
        } catch (Throwable t) {
            throw ladder$rethrow(t);
        }
    }

    @Unique
    private static RuntimeException ladder$rethrow(Throwable t) {
        if (t instanceof RuntimeException r) {
            throw r;
        }
        if (t instanceof Error e) {
            throw e;
        }
        throw new IllegalStateException(t);
    }
}
