/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.function.BooleanSupplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import ladder.rung1206.misc.ServerFatal;
import net.minecraft.server.MinecraftServer;

/** 1.21's fatal exception of a server (set from any thread: MinecraftServer.setFatalException): its next tick throws it */
@Mixin(value = MinecraftServer.class, priority = 500)
abstract class MinecraftServerFatalMixin {
    @Inject(method = "tickServer", at = @At("HEAD"))
    private void ladder$fatal(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        ServerFatal.rethrow();
    }
}
