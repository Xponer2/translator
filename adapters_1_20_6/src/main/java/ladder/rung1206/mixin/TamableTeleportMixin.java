/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.misc.TailAdapters;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/** 1.21's {@code TamableAnimal.tryToTeleportToOwner()} on 1.20.6 (added: a mod's tame animal overrides it or calls super). */
@Mixin(TamableAnimal.class)
abstract class TamableTeleportMixin extends Animal {
    TamableTeleportMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    public void tryToTeleportToOwner() {
        TailAdapters.tryToTeleportToOwner((TamableAnimal) (Object) this);
    }
}
