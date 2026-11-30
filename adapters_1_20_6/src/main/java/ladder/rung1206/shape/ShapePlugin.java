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
        if (mixinClassName.endsWith(".EnchantmentEngineMixin")) {
            // 1.21's enchantment effect members: only on a pack that carries their effect classes (their types are in them)
            return carried("ladder/carried_1_20_6/net/minecraft/world/item/enchantment/ConditionalEffect.class")
                    && carried("ladder/carried_1_20_6/net/minecraft/world/item/enchantment/EnchantedItemInUse.class")
                    && carried("ladder/carried_1_20_6/net/minecraft/world/item/enchantment/effects/EnchantmentLocationBasedEffect.class")
                    && carried("ladder/carried_1_20_6/net/minecraft/world/item/enchantment/EnchantmentEffectComponents.class");
        }
        if (mixinClassName.endsWith(".BufferBuilderLifecycleMixin")) {
            // 1.21's vertex lifecycle on BufferBuilder: only for iris, whose mixins into the builder assume it
            return modLoaded("iris");
        }
        if (mixinClassName.endsWith(".BufferBuilderPendingMixin")) {
            // 1.20.6's calls into a vertex 1.21's protocol began: without iris (its lifecycle takes both protocols)
            return !modLoaded("iris");
        }
        return true;
    }

    /** whether a class file is in the game's jars (the carried library's: the pack's mods named that class) */
    private static boolean carried(String path) {
        for (ClassLoader loader : new ClassLoader[] {ShapePlugin.class.getClassLoader(), Thread.currentThread().getContextClassLoader()}) {
            try {
                if (loader != null && loader.getResource(path) != null) {
                    return true;
                }
            } catch (RuntimeException e) {
                // (not this loader's to say)
            }
        }
        return false;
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
