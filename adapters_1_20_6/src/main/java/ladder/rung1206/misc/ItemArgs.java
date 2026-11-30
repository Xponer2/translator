/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import java.util.function.Consumer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/**
 * 1.21's values of {@code ItemStack.hurtAndBreak(amount, level, entity, onBreak)} made of 1.20.6's
 * {@code hurtAndBreak(amount, random, entity, onBreak)} (an A row's plan: a mixin's handler of the 1.21 call, fabric's
 * custom damage handler): the entity's level, and the break callback as a consumer of the item (Conversions turns it
 * back into the same runnable when the handler passes it on).
 */
public final class ItemArgs {
    private ItemArgs() {
    }

    /** the level the item wears in: the entity's (1.20.6 wears items on the server only) */
    public static ServerLevel level(LivingEntity entity) {
        return entity != null && entity.level() instanceof ServerLevel server ? server : null;
    }

    /** 1.20.6's break callback as 1.21's consumer of the broken item */
    public static Consumer<Item> onBreak(Runnable broken) {
        return broken == null ? null : new BreakCallback(broken);
    }

    /** a consumer made of a runnable, which converts back to it */
    public record BreakCallback(Runnable broken) implements Consumer<Item> {
        @Override
        public void accept(Item item) {
            this.broken.run();
        }
    }
}
