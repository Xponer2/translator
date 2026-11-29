/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

/**
 * 1.21's {@code RenderSection.setCompiled(compiled)}: a section's compiled state set after a rebuild, its cancel count
 * reset, the level renderer told (physics-mod injects into it). 1.20.6 does these steps inline in the rebuild task, which
 * goes through this method (RebuildTaskCompileMixin).
 */
@Mixin(value = SectionRenderDispatcher.RenderSection.class, priority = 500)
abstract class RenderSectionCompiledMixin {
    @Shadow
    @Final
    public AtomicReference<SectionRenderDispatcher.CompiledSection> compiled;

    @Shadow
    @Final
    AtomicInteger initialCompilationCancelCount;

    @Shadow
    @Final
    SectionRenderDispatcher this$0;

    void setCompiled(SectionRenderDispatcher.CompiledSection section) {
        this.compiled.set(section);
        this.initialCompilationCancelCount.set(0);
        this.this$0.renderer.addRecentlyCompiledSection((SectionRenderDispatcher.RenderSection) (Object) this);
    }
}
