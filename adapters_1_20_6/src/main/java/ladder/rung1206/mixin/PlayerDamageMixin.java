/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/** 1.21's {@code Player.getEnchantedDamage(target, damage, source)} on 1.20.6 (added to the class): the damage with the main hand's bonus against the target, as 1.20.6's attack adds it. */
@Mixin(Player.class)
abstract class PlayerDamageMixin extends LivingEntity {
    PlayerDamageMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    protected float getEnchantedDamage(Entity target, float damage, DamageSource source) {
        return damage + EnchantmentHelper.getDamageBonus(this.getMainHandItem(), target.getType());
    }
}
