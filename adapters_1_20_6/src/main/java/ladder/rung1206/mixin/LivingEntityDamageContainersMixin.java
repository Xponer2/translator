/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Stack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import ladder.rung1206.misc.MoreAdapters;
import ladder.rung1206.provided.DamageContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.ShieldBlockEvent;

/**
 * NeoForge 21's damage containers of a living entity: the field damageContainers, a hit's container pushed when hurt
 * begins and taken off when that hurt returns (the containers of inner hits a mixin cut short with it); its new damage
 * is the amount hurt hands to actuallyHurt (a mod's own actuallyHurt reads it there: touhou's maid), its blocked and
 * shield damage the shield block event's. A hurt a mixin cancels before it returns leaves its container until the
 * entity's next hurt that no other hurt is under (it begins with an empty stack). The game's own 1.20.6 damage steps
 * stay its own.
 */
@Mixin(value = LivingEntity.class, priority = 500)
abstract class LivingEntityDamageContainersMixin {
    /** NeoForge 21's field: the containers of the hits in progress */
    protected Stack<DamageContainer> damageContainers = new Stack<>();

    /** the frames of a living entity's hurt on this thread's stack, at most 2 counted (2: under another hurt) */
    @Unique
    private static int ladder$hurtFrames() {
        long found = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(frames -> frames.limit(256)
                .filter(f -> f.getMethodName().equals("hurt") && LivingEntity.class.isAssignableFrom(f.getDeclaringClass()))
                .limit(2).count());
        return (int) found;
    }

    @Inject(method = "hurt", at = @At("HEAD"))
    private void ladder$pushContainer(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!this.damageContainers.isEmpty() && ladder$hurtFrames() < 2) {
            // (no hurt under this one: what is left was a cancelled hurt's)
            this.damageContainers.clear();
        }
        this.damageContainers.push(new DamageContainer(source, amount));
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void ladder$popContainer(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        // this hurt's own container off, with any an inner hurt left above it; none of those under it
        for (int i = this.damageContainers.size() - 1; i >= 0; i--) {
            DamageContainer c = this.damageContainers.get(i);
            if (c.getSource() == source && c.getOriginalDamage() == amount) {
                while (this.damageContainers.size() > i) {
                    this.damageContainers.pop();
                }
                return;
            }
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

    /** the shield block event's outcome in the hit's container: its blocked damage and the shield's own */
    @ModifyExpressionValue(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/CommonHooks;onShieldBlock(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;F)Lnet/neoforged/neoforge/event/entity/living/ShieldBlockEvent;"))
    private ShieldBlockEvent ladder$containerShield(ShieldBlockEvent event) {
        if (!this.damageContainers.isEmpty() && !event.isCanceled()) {
            this.damageContainers.peek().ladder$setShield(event.getBlockedDamage(), MoreAdapters.shieldDamage(event));
        }
        return event;
    }
}
