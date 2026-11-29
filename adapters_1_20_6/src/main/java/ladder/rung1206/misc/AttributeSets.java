/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import java.util.Set;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;

/** 1.21's attributesToSync and attributesToUpdate of an attribute map (AttributeMapSetsMixin). */
public interface AttributeSets {
    Set<AttributeInstance> ladder$attributesToSync();

    void ladder$setAttributesToSync(Set<AttributeInstance> set);

    Set<AttributeInstance> ladder$attributesToUpdate();

    void ladder$setAttributesToUpdate(Set<AttributeInstance> set);
}
