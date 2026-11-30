/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

import java.nio.ByteBuffer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;

/**
 * 1.21's {@code MeshData} (a finished buffer of vertices) over 1.20.6's {@code BufferBuilder.RenderedBuffer}: what
 * {@code BufferBuilder.buildOrThrow()} gives and the uploaders take (ladder.rung1206.render.VertexAdapters).
 */
public final class MeshData implements AutoCloseable {
    private final BufferBuilder.RenderedBuffer buffer;
    /** the handles of 1.21's vertexBuffer and indexBuffer fields, made when a mod reads them (render/MeshResults) */
    private Handle[] handles;

    public MeshData(BufferBuilder.RenderedBuffer buffer) {
        this.buffer = buffer;
    }

    /** the 1.20.6 buffer under it */
    public BufferBuilder.RenderedBuffer buffer() {
        return this.buffer;
    }

    public ByteBuffer vertexBuffer() {
        return this.buffer.vertexBuffer();
    }

    public ByteBuffer indexBuffer() {
        return this.buffer.indexBuffer();
    }

    public DrawState drawState() {
        BufferBuilder.DrawState state = this.buffer.drawState();
        return new DrawState(state.format(), state.vertexCount(), state.indexCount(), state.mode(), state.indexType());
    }

    /**
     * 1.21's {@code sortQuads(buffer, sorting)}: sorts the quads' indices for translucent drawing. 1.20.6 sorts while its
     * builder ends (setQuadSorting), and this buffer has ended: its quads stay in their order (a translucent batch may
     * overlap in another order); no sort state is kept.
     */
    public ladder.carried_1_20_6.com.mojang.blaze3d.vertex.MeshData$SortState sortQuads(
            ladder.carried_1_20_6.com.mojang.blaze3d.vertex.ByteBufferBuilder buffer, com.mojang.blaze3d.vertex.VertexSorting sorting) {
        return null;
    }

    /** the handle of field i (0 vertices, 1 indices), made the first time */
    public synchronized Object handle(int i, java.util.function.Supplier<? extends Handle> make) {
        if (this.handles == null) {
            this.handles = new Handle[2];
        }
        if (this.handles[i] == null) {
            this.handles[i] = make.get();
        }
        return this.handles[i].value();
    }

    /** a handle of field i given by a mod (its write of 1.21's field) */
    public synchronized void setHandle(int i, Handle handle) {
        if (this.handles == null) {
            this.handles = new Handle[2];
        }
        this.handles[i] = handle;
    }

    @Override
    public void close() {
        boolean kept = false;
        Handle[] made;
        synchronized (this) {
            made = this.handles;
        }
        if (made != null) {
            for (Handle handle : made) {
                if (handle != null && handle.closeAndKept()) {
                    // (a mod kept the buffer past its use: 1.21 frees none of it then)
                    kept = true;
                }
            }
        }
        if (!kept) {
            this.buffer.release();
        }
    }

    /** a handle of 1.21's buffer fields: its value, and its close, which a mod may cancel (then it stays open) */
    public interface Handle {
        Object value();

        boolean closeAndKept();
    }

    /** 1.21's {@code MeshData.DrawState} */
    public record DrawState(VertexFormat format, int vertexCount, int indexCount, VertexFormat.Mode mode, VertexFormat.IndexType indexType) {
    }
}
