/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import ladder.rung1206.shape.AddedTo;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

/**
 * The member an adapters' mixin adds to a render section (RenderSectionCompiledMixin), for the other adapters' calls: the
 * build turns a cast to this class and its calls into the section's own. Never instantiated.
 */
@AddedTo("net/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection")
public abstract class RenderSectionAdded {
    private RenderSectionAdded() {
    }

    /** 1.21's {@code RenderSection.setCompiled(compiled)} */
    public abstract void setCompiled(SectionRenderDispatcher.CompiledSection section);
}
