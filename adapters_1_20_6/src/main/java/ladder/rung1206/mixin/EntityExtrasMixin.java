/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** 1.21's {@code Entity.getRandom()}, {@code getWeaponItem()} and {@code moveTo(Vec3, yRot, xRot)} on 1.20.6 (added to the class: a mod entity's super calls and overrides reach them; LivingEntity's own getRandom stays). */
@Mixin(Entity.class)
abstract class EntityExtrasMixin {
    @Shadow
    @Final
    protected RandomSource random;

    public RandomSource getRandom() {
        return this.random;
    }

    @Nullable
    public ItemStack getWeaponItem() {
        return null;
    }

    /** 1.21's {@code moveTo(pos, yRot, xRot)} of a vector */
    public void moveTo(net.minecraft.world.phys.Vec3 pos, float yRot, float xRot) {
        ((Entity) (Object) this).moveTo(pos.x, pos.y, pos.z, yRot, xRot);
    }
}
