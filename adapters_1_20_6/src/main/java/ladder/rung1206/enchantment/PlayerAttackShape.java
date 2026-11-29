/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Player.attack in 1.21's shape (an inline-call shape patch puts these bodies in place of 1.20.6's calls of the same
 * name): 1.21 runs a hit's enchantment effects by one EnchantmentHelper.doPostAttackEffects(level, target, source) on the
 * server, where 1.20.6 calls doPostHurtEffects and doPostDamageEffects; a mod's mixin wraps that call (Cobblemon skips it
 * on an immune Pokemon). doPostAttackEffects runs 1.20.6's two, in their order.
 */
public final class PlayerAttackShape {
    private PlayerAttackShape() {
    }

    /** 1.20.6's doPostHurtEffects(target, player): run by doPostAttackEffects below */
    public static void doPostHurtEffects(LivingEntity target, Entity attacker) {
    }

    /** 1.20.6's doPostDamageEffects(player, target): 1.21's doPostAttackEffects of the player's attack, on the server */
    public static void doPostDamageEffects(LivingEntity attacker, Entity target) {
        if (attacker.level() instanceof ServerLevel level) {
            AddedEnchantmentHelper.doPostAttackEffects(level, target, attacker.damageSources().playerAttack((Player) attacker));
        }
    }
}
