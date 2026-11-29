/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import javax.annotation.Nullable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * The player breaking a block on this thread (MiningContextMixin, around 1.20.6's ServerPlayerGameMode.destroyBlock):
 * NeoForge 21's getExpDrop of a breaker and a tool gets them from it. Elsewhere (an explosion, a mod's own break) there is
 * none, and the tool is a stand-in of 1.20.6's fortune and silk touch levels.
 */
public final class MiningContext {
    private static final ThreadLocal<ServerPlayer> MINING = new ThreadLocal<>();

    private MiningContext() {
    }

    public static void begin(ServerPlayer player) {
        MINING.set(player);
    }

    public static void end() {
        MINING.remove();
    }

    @Nullable
    public static Entity breaker() {
        return MINING.get();
    }

    public static ItemStack tool(int fortune, int silkTouch) {
        ServerPlayer player = MINING.get();
        return player != null ? player.getMainHandItem() : TailAdapters.toolWith(fortune, silkTouch);
    }
}
