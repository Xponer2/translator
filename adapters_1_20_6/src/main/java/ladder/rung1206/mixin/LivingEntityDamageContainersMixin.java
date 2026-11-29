/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Stack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ladder.rung1206.provided.DamageContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * NeoForge 21's damage containers of a living entity: the field damageContainers, a hit's container pushed when hurt
 * begins and popped when it ends; its new damage is the amount hurt hands to actuallyHurt (a mod's own actuallyHurt reads
 * it there: touhou's maid). The game's own 1.20.6 damage steps stay its own.
 */
@Mixin(value = LivingEntity.class, priority = 500)
abstract class LivingEntityDamageContainersMixin {
    /** NeoForge 21's field: the containers of the hits in progress */
    protected Stack<DamageContainer> damageContainers = new Stack<>();

    @Inject(method = "hurt", at = @At("HEAD"))
    private void ladder$pushContainer(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        // (a hurt a mixin cancelled before its end left its container: never more than a hit's worth)
        if (this.damageContainers.size() > 16) {
            this.damageContainers.clear();
        }
        this.damageContainers.push(new DamageContainer(source, amount));
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void ladder$popContainer(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!this.damageContainers.isEmpty()) {
            this.damageContainers.pop();
        }
    }

    @ModifyArg(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V"), index = 1)
    private float ladder$containerDamage(float amount) {
        if (!this.damageContainers.isEmpty()) {
            this.damageContainers.peek().setNewDamage(amount);
        }
        return amount;
    }
}
