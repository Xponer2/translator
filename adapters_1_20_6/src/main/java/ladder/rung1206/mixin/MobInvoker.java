/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;

/** 1.20.6's protected Mob members the adapters call (1.21's enchantSpawnedWeapon of a difficulty: TailAdapters). */
@Mixin(Mob.class)
public interface MobInvoker {
    @Invoker("enchantSpawnedWeapon")
    void ladder$enchantSpawnedWeapon(RandomSource random, float multiplier);
}
