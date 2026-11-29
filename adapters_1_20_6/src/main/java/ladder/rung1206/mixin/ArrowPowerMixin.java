/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import ladder.rung1206.entity.ArrowWeapon;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ProjectileWeaponItem;

/** 1.20.6's bow adds its power to an arrow, unless the arrow's 1.21 constructor took it from the same weapon already */
@Mixin(ProjectileWeaponItem.class)
abstract class ArrowPowerMixin {
    @ModifyExpressionValue(method = "createProjectile", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getItemEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/item/ItemStack;)I",
            ordinal = 0))
    private int ladder$powerOnce(int power, @Local AbstractArrow arrow) {
        return ((ArrowWeapon) arrow).ladder$powerApplied() ? 0 : power;
    }
}
