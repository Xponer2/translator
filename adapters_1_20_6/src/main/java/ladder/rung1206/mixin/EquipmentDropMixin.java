/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import ladder.rung1206.enchantment.AddedEnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;

/** A mob's equipment drop chance goes through 1.21's EnchantmentHelper.processEquipmentDropChance (a mod's point), as 1.21's drops do. */
@Mixin(Mob.class)
abstract class EquipmentDropMixin {
    @WrapOperation(method = "dropCustomDeathLoot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;getEquipmentDropChance(Lnet/minecraft/world/entity/EquipmentSlot;)F"))
    private float ladder$dropChance(Mob mob, EquipmentSlot slot, Operation<Float> original, @Local(argsOnly = true) DamageSource source) {
        float chance = original.call(mob, slot);
        return chance != 0.0F && mob.level() instanceof ServerLevel level ? AddedEnchantmentHelper.processEquipmentDropChance(level, mob, source, chance) : chance;
    }
}
