/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import ladder.rung1206.misc.VillagerCompost;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;

/** NeoForge 21's villager flag of a compostable on 20.6's (one of chance alone): false unless a mod's 21 constructor set it. */
@Mixin(Compostable.class)
abstract class CompostableFlagMixin implements VillagerCompost {
    @Unique
    private boolean ladder$canVillagerCompost;

    @Override
    public boolean ladder$canVillagerCompost() {
        return this.ladder$canVillagerCompost;
    }

    @Override
    public void ladder$setCanVillagerCompost(boolean can) {
        this.ladder$canVillagerCompost = can;
    }
}
