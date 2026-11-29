/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.21's {@code LivingEntity.getWeaponItem()}: its main hand (added to the class). */
@Mixin(LivingEntity.class)
abstract class LivingWeaponMixin extends net.minecraft.world.entity.Entity {
    LivingWeaponMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    public ItemStack getWeaponItem() {
        return ((LivingEntity) (Object) this).getMainHandItem();
    }
}
