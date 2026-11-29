/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 1.21's {@code Player.setIgnoreFallDamageFromCurrentImpulse(ignore)} on 1.20.6 (added): after a mod launches the player
 * (a mace's or a boss's impulse), the fall that ends it does no damage, once.
 */
@Mixin(Player.class)
abstract class PlayerImpulseMixin extends LivingEntity {
    @Unique
    private boolean ladder$ignoreFallDamageFromCurrentImpulse;

    PlayerImpulseMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    public void setIgnoreFallDamageFromCurrentImpulse(boolean ignore) {
        this.ladder$ignoreFallDamageFromCurrentImpulse = ignore;
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void ladder$ignoreImpulseFall(float distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (this.ladder$ignoreFallDamageFromCurrentImpulse) {
            this.ladder$ignoreFallDamageFromCurrentImpulse = false;
            cir.setReturnValue(false);
        }
    }
}
