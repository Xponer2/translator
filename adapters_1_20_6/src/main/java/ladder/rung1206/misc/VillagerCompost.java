/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;

/** NeoForge 21's {@code Compostable.canVillagerCompost} on 20.6's compostable (CompostableFlagMixin), which farmers' composting asks (WorkAtComposterMixin). */
public interface VillagerCompost {
    boolean ladder$canVillagerCompost();

    void ladder$setCanVillagerCompost(boolean can);

    /** NeoForge 21's {@code new Compostable(chance, canVillagerCompost)} (an X row) */
    static Compostable compostable(float chance, boolean canVillagerCompost) {
        Compostable compostable = new Compostable(chance);
        ((VillagerCompost) (Object) compostable).ladder$setCanVillagerCompost(canVillagerCompost);
        return compostable;
    }

    /** NeoForge 21's {@code compostable.canVillagerCompost()} (an X row) */
    static boolean canVillagerCompost(Compostable compostable) {
        return ((VillagerCompost) (Object) compostable).ladder$canVillagerCompost();
    }
}
