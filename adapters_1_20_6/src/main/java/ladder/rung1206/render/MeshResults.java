/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import ladder.carried_1_20_6.com.mojang.blaze3d.vertex.ByteBufferBuilder;
import ladder.rung1206.provided.MeshData;

/**
 * 1.21's {@code MeshData.vertexBuffer} and {@code indexBuffer} fields (F rows): the mesh's buffers as
 * {@code ByteBufferBuilder.Result} objects. A mod takes them to change how they are released (physics-mod's mixin into
 * {@code Result.close()} keeps a mesh's memory past its upload). Each mesh that is asked gets a handle of its own: a
 * real Result of a tiny byte buffer (its own memory is never read; the mesh's data stays 1.20.6's rendered buffer, which
 * {@code vertexBuffer()} gives). The mesh closes its handles when it closes; a handle that stays open (its close was
 * cancelled) keeps the mesh's rendered buffer too. Loaded only by mods that read the fields (they name ByteBufferBuilder,
 * so the pack carries it).
 */
public final class MeshResults {
    private MeshResults() {
    }

    /** {@code mesh.vertexBuffer}: the handle of the vertex data (null for an index-only mesh, as 1.21's) */
    public static ByteBufferBuilder.Result vertexBuffer(MeshData mesh) {
        if (mesh.vertexBuffer() == null) {
            return null;
        }
        return (ByteBufferBuilder.Result) mesh.handle(0, MeshResults::handle);
    }

    /** {@code mesh.indexBuffer}: the handle of the index data (null when the mesh's indices are sequential, as 1.21's) */
    public static ByteBufferBuilder.Result indexBuffer(MeshData mesh) {
        if (mesh.indexBuffer() == null) {
            return null;
        }
        return (ByteBufferBuilder.Result) mesh.handle(1, MeshResults::handle);
    }

    /**
     * a write of {@code mesh.indexBuffer} (sodium's accessor, after it sorted a mesh's quads itself): the handle the mesh
     * gives from then on (and closes with it). 1.20.6 draws the rendered buffer's own indices.
     */
    public static void setIndexBuffer(MeshData mesh, ByteBufferBuilder.Result result) {
        mesh.setHandle(1, result == null ? null : new Handle(null, result));
    }

    /** a write of {@code mesh.vertexBuffer}: as the index buffer's */
    public static void setVertexBuffer(MeshData mesh, ByteBufferBuilder.Result result) {
        mesh.setHandle(0, result == null ? null : new Handle(null, result));
    }

    private static Handle handle() {
        ByteBufferBuilder bytes = new ByteBufferBuilder(8);
        bytes.reserve(1);
        return new Handle(bytes, bytes.build());
    }

    /** a handle and the tiny byte buffer it is a result of */
    record Handle(ByteBufferBuilder bytes, ByteBufferBuilder.Result result) implements MeshData.Handle {
        @Override
        public Object value() {
            return this.result;
        }

        /** closes the handle (a mod's mixin may cancel that); true when it stays open */
        @Override
        public boolean closeAndKept() {
            this.result.close();
            boolean kept;
            try {
                // (a closed result's buffer is no longer valid: its byte buffer's generation moved on)
                this.result.byteBuffer();
                kept = true;
            } catch (IllegalStateException e) {
                kept = false;
            }
            if (!kept && this.bytes != null) {
                this.bytes.close();
            }
            return kept;
        }
    }
}
