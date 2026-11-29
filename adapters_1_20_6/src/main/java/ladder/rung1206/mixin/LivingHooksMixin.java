/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.Level;

/**
 * 1.21's LivingEntity hooks on 1.20.6 (added to the class): {@code triggerOnDeathMobEffects(reason)}, which 1.20.6's
 * remove now calls where it ran the effects' removal inline (the same steps), and {@code getKnockback(target, source)}
 * (1.20.6's attack knockback: the attribute and the knockback enchantment), which mods shadow and override.
 */
@Mixin(value = LivingEntity.class, priority = 500)
abstract class LivingHooksMixin extends Entity {
    @Shadow
    protected Brain<?> brain;

    LivingHooksMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Shadow
    public abstract java.util.Collection<MobEffectInstance> getActiveEffects();

    protected void triggerOnDeathMobEffects(Entity.RemovalReason reason) {
        for (MobEffectInstance effect : this.getActiveEffects()) {
            effect.onMobRemoved((LivingEntity) (Object) this, reason);
        }
    }

    protected float getKnockback(Entity target, DamageSource source) {
        return ladder.rung1206.entity.EntityArgs.getKnockback((LivingEntity) (Object) this, target, source);
    }

    /**
     * @author ladder
     * @reason 1.21's shape of a living entity's removal (its effects' removal through the hook, 1.20.6's steps)
     */
    @Overwrite
    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
            this.triggerOnDeathMobEffects(reason);
        }
        super.remove(reason);
        this.brain.clearMemories();
    }
}
