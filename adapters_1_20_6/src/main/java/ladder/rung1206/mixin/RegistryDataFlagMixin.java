/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import ladder.rung1206.misc.TailAdapters;
import net.minecraft.resources.RegistryDataLoader;

/**
 * 1.21's {@code RegistryData.requiredNonEmpty} on 1.20.6: the flag 1.21's constructor takes (the K row hands it over:
 * TailAdapters) is kept on the registry data.
 */
@Mixin(RegistryDataLoader.RegistryData.class)
abstract class RegistryDataFlagMixin implements TailAdapters.RequiredNonEmpty {
    @Unique
    private boolean ladder$requiredNonEmpty;

    @Override
    public boolean ladder$requiredNonEmpty() {
        return this.ladder$requiredNonEmpty;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ladder$flag(CallbackInfo ci) {
        this.ladder$requiredNonEmpty = TailAdapters.takePendingRequiredNonEmpty();
    }

    /** 1.21's loader: a registry that must be non-empty and stayed empty is a loading error, as 1.21 reports it */
    @Mixin(RegistryDataLoader.class)
    abstract static class Loader {
        @Inject(method = "load(Lnet/minecraft/resources/RegistryDataLoader$LoadingFunction;Lnet/minecraft/core/RegistryAccess;Ljava/util/List;)Lnet/minecraft/core/RegistryAccess$Frozen;",
                at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z"))
        private static void ladder$requireNonEmpty(RegistryDataLoader.LoadingFunction loading, net.minecraft.core.RegistryAccess access,
                List<RegistryDataLoader.RegistryData<?>> data, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<?> cir,
                @com.llamalad7.mixinextras.sugar.Local Map<net.minecraft.resources.ResourceKey<?>, Exception> errors,
                @com.llamalad7.mixinextras.sugar.Local(ordinal = 1) List<?> loaders) {
            for (Object loader : loaders) {
                RegistryDataLoader.Loader<?> l = (RegistryDataLoader.Loader<?>) loader;
                if (((TailAdapters.RequiredNonEmpty) (Object) l.data()).ladder$requiredNonEmpty() && l.registry().size() == 0) {
                    errors.put(l.registry().key(), new IllegalStateException("Registry must be non-empty"));
                }
            }
        }
    }
}
