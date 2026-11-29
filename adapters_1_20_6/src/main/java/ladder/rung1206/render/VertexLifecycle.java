/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

/**
 * 1.21's vertex lifecycle on a 1.20.6 BufferBuilder (BufferBuilderLifecycleMixin, on only when iris is loaded: its
 * mixins into the builder assume it): a vertex opens at addVertex (vertex(x, y, z) here), its elements are written at
 * their offsets in it in any order (beginElement), and it closes when the next one opens or the builder ends
 * (endLastVertex). The views of 1.21's fields (BuilderViews) read this state when the builder has it.
 */
public interface VertexLifecycle {
    /** the open vertex's address, -1 when none */
    long ladder$vertexPointer();

    void ladder$setVertexPointer(long pointer);

    /** the masks of the open vertex's elements not written yet */
    int ladder$elementsToFill();

    void ladder$setElementsToFill(int mask);

    /** 1.21's beginVertex(): the last vertex closed, a new one's room at the write position, its address */
    long ladder$beginVertex();
}
