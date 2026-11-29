/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.shape;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * The adapters' mixin config plugin: the shape patches ({@link ShapePatches}) are applied to their classes in the
 * pre-apply of the empty ShapeTargetsMixin. Mixin pre-applies every mixin of a class before it applies any, so the mods'
 * mixins find the patched class.
 */
public final class ShapePlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".BufferBuilderLifecycleMixin")) {
            // 1.21's vertex lifecycle on BufferBuilder: only for iris, whose mixins into the builder assume it
            return modLoaded("iris");
        }
        return true;
    }

    private static boolean modLoaded(String id) {
        try {
            net.neoforged.fml.loading.LoadingModList list = net.neoforged.fml.loading.LoadingModList.get();
            return list != null && list.getModFileById(id) != null;
        } catch (RuntimeException | LinkageError e) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (!mixinClassName.endsWith(".ShapeTargetsMixin") && !mixinClassName.endsWith(".ShapeTargetsInterfaceMixin")
                && !mixinClassName.endsWith(".ShapeTargetsCommonInterfaceMixin")
                && !mixinClassName.endsWith(".ShapeTargetsClientMixin")) {
            return;
        }
        for (String why : ShapePatches.apply(targetClass, ShapePatches.load())) {
            if (why != null) {
                throw new IllegalStateException("shape patch on " + targetClassName + ": " + why);
            }
        }
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
