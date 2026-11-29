/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.misc.TailAdapters;
import net.minecraft.world.level.Explosion;

/** 1.21's {@code Explosion.canTriggerBlocks()} on 1.20.6 (added: a mod's explosion overrides it, Cataclysm's; its calls are virtual). */
@Mixin(Explosion.class)
abstract class ExplosionTriggerMixin {
    public boolean canTriggerBlocks() {
        return TailAdapters.canTriggerBlocks((Explosion) (Object) this);
    }
}
