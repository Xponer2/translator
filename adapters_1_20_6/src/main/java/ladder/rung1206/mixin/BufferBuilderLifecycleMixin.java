/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultedVertexConsumer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;

import ladder.rung1206.render.BuilderBuffers;
import ladder.rung1206.render.VertexFormats;
import ladder.rung1206.render.VertexLifecycle;
import net.minecraft.util.Mth;

/**
 * 1.21's vertex lifecycle on 1.20.6's BufferBuilder, on only when iris is loaded (ShapePlugin): iris's mixins into the
 * builder assume it, and with a shader pack its formats have elements 1.20.6's element-by-element writing never visits.
 * A vertex opens at {@code vertex(x, y, z)} (1.21's addVertex; its room taken at the write position, the position
 * written), its elements are written at their offsets in it in any order ({@code beginElement}: 1.20.6's color, uv,
 * overlayCoords, uv2 and normal go there), and it closes when the next opens or the builder ends ({@code endLastVertex}:
 * 1.21's checks, a lines mode's doubling); endVertex() does nothing. 1.20.6's whole-vertex call takes the fast path as
 * 1.21's addVertex of a whole vertex. The views of 1.21's fields (BuilderViews) read this state.
 */
@Mixin(value = BufferBuilder.class, priority = 500)
abstract class BufferBuilderLifecycleMixin extends DefaultedVertexConsumer implements VertexLifecycle {
    @Unique
    private static final boolean LADDER$LITTLE_ENDIAN = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;

    @Shadow
    public ByteBuffer buffer;
    @Shadow
    public int nextElementByte;
    @Shadow
    public int vertices;
    @Shadow
    public VertexFormat format;
    @Shadow
    private VertexFormat.Mode mode;
    @Shadow
    private boolean fastFormat;
    @Shadow
    private boolean fullFormat;
    @Shadow
    private boolean building;

    @Shadow
    public abstract void ensureCapacity(int bytes);

    /** the open vertex's address (-1: none) */
    @Unique
    private long ladder$pointer = -1L;
    /** the open vertex's elements not written yet (1.21's ids' masks) */
    @Unique
    private int ladder$toFill;
    /** the format's elements, their offsets and masks; the masks of all but the position (set when the batch begins) */
    @Unique
    private VertexFormatElement[] ladder$elements = new VertexFormatElement[0];
    @Unique
    private int[] ladder$offsets = new int[0];
    @Unique
    private int[] ladder$masks = new int[0];
    @Unique
    private int ladder$initialToFill;
    @Unique
    private int ladder$positionOffset;

    @Inject(method = "begin", at = @At("TAIL"))
    private void ladder$lifecycleBegin(VertexFormat.Mode mode, VertexFormat format, CallbackInfo ci) {
        VertexFormat f = this.format;
        List<VertexFormatElement> list = f.getElements();
        int n = list.size();
        this.ladder$elements = list.toArray(new VertexFormatElement[0]);
        this.ladder$offsets = new int[n];
        this.ladder$masks = new int[n];
        int all = 0;
        this.ladder$positionOffset = 0;
        for (int i = 0; i < n; i++) {
            VertexFormatElement e = this.ladder$elements[i];
            this.ladder$offsets[i] = f.getOffset(i);
            if (e.getUsage() == VertexFormatElement.Usage.PADDING) {
                continue;
            }
            this.ladder$masks[i] = VertexFormats.mask(e);
            if (e.getUsage() == VertexFormatElement.Usage.POSITION) {
                this.ladder$positionOffset = this.ladder$offsets[i];
            } else {
                all |= this.ladder$masks[i];
            }
        }
        this.ladder$initialToFill = all;
        this.ladder$pointer = -1L;
        this.ladder$toFill = 0;
    }

    // ---------------------------------------------------------------- the state (VertexLifecycle)

    @Override
    public long ladder$vertexPointer() {
        return this.ladder$pointer;
    }

    @Override
    public void ladder$setVertexPointer(long pointer) {
        this.ladder$pointer = pointer;
    }

    @Override
    public int ladder$elementsToFill() {
        return this.ladder$toFill;
    }

    @Override
    public void ladder$setElementsToFill(int mask) {
        this.ladder$toFill = mask;
    }

    @Override
    public long ladder$beginVertex() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }
        this.endLastVertex();
        int size = this.format.getVertexSize();
        // (room for a lines mode's double too: 1.20.6 keeps a vertex's room ahead of its writes)
        this.ensureCapacity(size * 2);
        long address = MemoryUtil.memAddress(this.buffer) + this.nextElementByte;
        this.nextElementByte += size;
        this.vertices++;
        this.ladder$pointer = address;
        BuilderBuffers.syncPointer((BufferBuilder) (Object) this);
        return address;
    }

    // ---------------------------------------------------------------- 1.21's members (iris's points and shadows)

    /** 1.21's endLastVertex(): the open vertex checked and, in a lines mode, doubled */
    private void endLastVertex() {
        if (this.vertices != 0 && this.ladder$pointer != -1L) {
            if (this.ladder$toFill != 0) {
                StringBuilder missing = new StringBuilder();
                for (int i = 0; i < this.ladder$elements.length; i++) {
                    if ((this.ladder$toFill & this.ladder$masks[i]) != 0) {
                        missing.append(missing.length() == 0 ? "" : ", ").append(this.ladder$elements[i]);
                    }
                }
                throw new IllegalStateException("Missing elements in vertex: " + missing);
            }
            if (this.mode == VertexFormat.Mode.LINES || this.mode == VertexFormat.Mode.LINE_STRIP) {
                int size = this.format.getVertexSize();
                this.ensureCapacity(size * 2);
                long at = MemoryUtil.memAddress(this.buffer) + this.nextElementByte;
                MemoryUtil.memCopy(at - size, at, size);
                this.nextElementByte += size;
                this.vertices++;
                BuilderBuffers.syncPointer((BufferBuilder) (Object) this);
            }
        }
    }

    /** 1.21's beginElement(element): the element's address in the open vertex, -1 when it is written already or not there */
    protected long beginElement(VertexFormatElement element) {
        for (int i = 0; i < this.ladder$elements.length; i++) {
            if (this.ladder$elements[i] == element) {
                return this.ladder$element(i);
            }
        }
        return -1L;
    }

    @Unique
    private long ladder$element(int i) {
        int mask = this.ladder$masks[i];
        int left = this.ladder$toFill & ~mask;
        if (mask == 0 || left == this.ladder$toFill) {
            return -1L;
        }
        this.ladder$toFill = left;
        if (this.ladder$pointer == -1L) {
            throw new IllegalArgumentException("Not currently building vertex");
        }
        return this.ladder$pointer + this.ladder$offsets[i];
    }

    /** the format's element of a usage and index (an index -1: any), as its address in the open vertex (or -1) */
    @Unique
    private long ladder$element(VertexFormatElement.Usage usage, int index) {
        for (int i = 0; i < this.ladder$elements.length; i++) {
            VertexFormatElement e = this.ladder$elements[i];
            if (e.getUsage() == usage && (index < 0 || e.getIndex() == index)) {
                return this.ladder$element(i);
            }
        }
        return -1L;
    }

    /** 1.21's setNormal(x, y, z) (iris's shadow) */
    public VertexConsumer setNormal(float x, float y, float z) {
        return this.normal(x, y, z);
    }

    // ---------------------------------------------------------------- 1.20.6's writes, the 1.21 way

    /** 1.21's addVertex(x, y, z): a vertex opened, its position written */
    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        long at = this.ladder$beginVertex() + this.ladder$positionOffset;
        this.ladder$toFill = this.ladder$initialToFill;
        MemoryUtil.memPutFloat(at, (float) x);
        MemoryUtil.memPutFloat(at + 4L, (float) y);
        MemoryUtil.memPutFloat(at + 8L, (float) z);
        if (this.defaultColorSet) {
            this.ladder$putColor(this.defaultR, this.defaultG, this.defaultB, this.defaultA);
        }
        return this;
    }

    @Unique
    private void ladder$putColor(int r, int g, int b, int a) {
        long at = this.ladder$element(VertexFormatElement.Usage.COLOR, -1);
        if (at != -1L) {
            MemoryUtil.memPutByte(at, (byte) r);
            MemoryUtil.memPutByte(at + 1L, (byte) g);
            MemoryUtil.memPutByte(at + 2L, (byte) b);
            MemoryUtil.memPutByte(at + 3L, (byte) a);
        }
    }

    @Inject(method = "color(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;", at = @At("HEAD"), cancellable = true)
    private void ladder$color(int r, int g, int b, int a, CallbackInfoReturnable<VertexConsumer> cir) {
        if (this.defaultColorSet) {
            throw new IllegalStateException();
        }
        this.ladder$putColor(r, g, b, a);
        cir.setReturnValue(this);
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        long at = this.ladder$element(VertexFormatElement.Usage.UV, 0);
        if (at != -1L) {
            MemoryUtil.memPutFloat(at, u);
            MemoryUtil.memPutFloat(at + 4L, v);
        }
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        return this.ladder$uvShort((short) u, (short) v, 1);
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        return this.ladder$uvShort((short) u, (short) v, 2);
    }

    @Unique
    private VertexConsumer ladder$uvShort(short u, short v, int index) {
        long at = this.ladder$element(VertexFormatElement.Usage.UV, index);
        if (at != -1L) {
            MemoryUtil.memPutShort(at, u);
            MemoryUtil.memPutShort(at + 2L, v);
        }
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        long at = this.ladder$element(VertexFormatElement.Usage.NORMAL, -1);
        if (at != -1L) {
            MemoryUtil.memPutByte(at, ladder$normal(x));
            MemoryUtil.memPutByte(at + 1L, ladder$normal(y));
            MemoryUtil.memPutByte(at + 2L, ladder$normal(z));
        }
        return this;
    }

    @Unique
    private static byte ladder$normal(float value) {
        return (byte) ((int) (Mth.clamp(value, -1.0F, 1.0F) * 127.0F) & 0xFF);
    }

    /** 1.21 closes a vertex when the next one opens: 1.20.6's end of a vertex does nothing */
    @Inject(method = "endVertex()V", at = @At("HEAD"), cancellable = true)
    private void ladder$endVertex(CallbackInfo ci) {
        ci.cancel();
    }

    /** 1.20.6's whole vertex: 1.21's addVertex of a whole vertex (the fast formats written at once, others element by element) */
    @Inject(method = "vertex(FFFFFFFFFIIFFF)V", at = @At("HEAD"), cancellable = true)
    private void ladder$wholeVertex(float x, float y, float z, float r, float g, float b, float a, float u, float v, int overlay, int light,
            float nx, float ny, float nz, CallbackInfo ci) {
        ci.cancel();
        if (this.defaultColorSet) {
            throw new IllegalStateException();
        }
        if (!this.fastFormat) {
            this.vertex(x, y, z);
            this.color(r, g, b, a);
            this.uv(u, v);
            this.overlayCoords(overlay);
            this.uv2(light);
            this.normal(nx, ny, nz);
            return;
        }
        long at = this.ladder$beginVertex();
        this.ladder$toFill = 0;
        MemoryUtil.memPutFloat(at, x);
        MemoryUtil.memPutFloat(at + 4L, y);
        MemoryUtil.memPutFloat(at + 8L, z);
        MemoryUtil.memPutByte(at + 12L, (byte) (int) (r * 255.0F));
        MemoryUtil.memPutByte(at + 13L, (byte) (int) (g * 255.0F));
        MemoryUtil.memPutByte(at + 14L, (byte) (int) (b * 255.0F));
        MemoryUtil.memPutByte(at + 15L, (byte) (int) (a * 255.0F));
        MemoryUtil.memPutFloat(at + 16L, u);
        MemoryUtil.memPutFloat(at + 20L, v);
        long next;
        if (this.fullFormat) {
            ladder$putPackedUv(at + 24L, overlay);
            next = at + 28L;
        } else {
            next = at + 24L;
        }
        ladder$putPackedUv(next, light);
        MemoryUtil.memPutByte(next + 4L, ladder$normal(nx));
        MemoryUtil.memPutByte(next + 5L, ladder$normal(ny));
        MemoryUtil.memPutByte(next + 6L, ladder$normal(nz));
    }

    @Unique
    private static void ladder$putPackedUv(long at, int packed) {
        if (LADDER$LITTLE_ENDIAN) {
            MemoryUtil.memPutInt(at, packed);
        } else {
            MemoryUtil.memPutShort(at, (short) (packed & 65535));
            MemoryUtil.memPutShort(at + 2L, (short) (packed >> 16 & 65535));
        }
    }

    /** the open vertex closes before the batch ends (1.21's build) */
    @Inject(method = {"end()Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;",
            "endOrDiscardIfEmpty()Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;"}, at = @At("HEAD"))
    private void ladder$closeAtEnd(CallbackInfoReturnable<?> cir) {
        if (this.building) {
            this.endLastVertex();
        }
        this.ladder$pointer = -1L;
        this.ladder$toFill = 0;
    }

    /** whole vertices put at once: the open vertex closes first */
    @Inject(method = "putBulkData(Ljava/nio/ByteBuffer;)V", at = @At("HEAD"))
    private void ladder$closeBeforeBulk(CallbackInfo ci) {
        this.endLastVertex();
        this.ladder$pointer = -1L;
        this.ladder$toFill = 0;
    }
}
