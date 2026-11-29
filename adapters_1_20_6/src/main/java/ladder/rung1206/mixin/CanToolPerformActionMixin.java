/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.neoforged.neoforge.common.ToolAction;
import net.neoforged.neoforge.common.loot.CanToolPerformAction;

/**
 * NeoForge 21's CanItemPerformAbility (20.6's CanToolPerformAction, an R row) keeps its ability in the field {@code
 * ability} (Jade's accessor reads it); 20.6's in {@code action}: the field is added, the action it is made with.
 */
@Mixin(value = CanToolPerformAction.class, priority = 500)
abstract class CanToolPerformActionMixin {
    /** NeoForge 21's field: the item ability (20.6's tool action) */
    ToolAction ability;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ladder$ability(ToolAction action, CallbackInfo ci) {
        this.ability = action;
    }
}
