/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import ladder.rung1206.enchantment.AddedEnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;

/**
 * 1.21's ProjectileWeaponItem.draw: the number of projectiles by EnchantmentHelper.processProjectileCount on the server
 * (Quark wraps that call: torch arrows shoot one), 1.20.6's multishot three; the rest is 1.20.6's.
 */
@Mixin(ProjectileWeaponItem.class)
abstract class ProjectileDrawMixin {
    @Shadow
    protected static ItemStack useAmmo(ItemStack weapon, ItemStack ammo, LivingEntity shooter, boolean multishot) {
        throw new AssertionError();
    }

    /**
     * @author ladder
     * @reason 1.21's shape: the projectile count of processProjectileCount, a mod's injection point
     */
    @Overwrite
    protected static List<ItemStack> draw(ItemStack weapon, ItemStack ammo, LivingEntity shooter) {
        if (ammo.isEmpty()) {
            return List.of();
        }
        int count = shooter.level() instanceof ServerLevel level ? AddedEnchantmentHelper.processProjectileCount(level, weapon, shooter, 1) : 1;
        List<ItemStack> list = new ArrayList<>(count);
        ItemStack copy = ammo.copy();
        for (int k = 0; k < count; k++) {
            list.add(useAmmo(weapon, k == 0 ? ammo : copy, shooter, k > 0));
        }
        return list;
    }
}
