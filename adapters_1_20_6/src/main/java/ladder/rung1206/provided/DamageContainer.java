/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

import net.minecraft.world.damagesource.DamageSource;

/**
 * NeoForge 21's {@code DamageContainer} (a P row): one hit's source, its first amount and the amount it comes to; the
 * damage events of the adapters share it (the lower game's own reductions stay its own).
 */
public class DamageContainer {
    private final DamageSource source;
    private final float originalDamage;
    private float newDamage;
    private int invulnerabilityTicks = 20;
    /** NeoForge 21's reductions by type (its Reduction enum, carried: the map is made when a mod sets one) */
    private java.util.Map<Object, Float> reductions;
    private float blockedDamage;
    private float shieldDamage;

    public DamageContainer(DamageSource source, float originalDamage) {
        this.source = source;
        this.originalDamage = originalDamage;
        this.newDamage = originalDamage;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public float getOriginalDamage() {
        return this.originalDamage;
    }

    public float getNewDamage() {
        return this.newDamage;
    }

    public void setNewDamage(float damage) {
        this.newDamage = damage;
    }

    public int getPostAttackInvulnerabilityTicks() {
        return this.invulnerabilityTicks;
    }

    public void setPostAttackInvulnerabilityTicks(int ticks) {
        this.invulnerabilityTicks = ticks;
    }

    /** NeoForge 21's reduction of a type so far (none: 0) */
    public float getReduction(ladder.carried_1_20_6.net.neoforged.neoforge.common.damagesource.DamageContainer$Reduction type) {
        return this.reductions == null ? 0.0F : this.reductions.getOrDefault(type, 0.0F);
    }

    /** NeoForge 21's setReduction(type, amount): kept, and taken off the new damage */
    public void setReduction(ladder.carried_1_20_6.net.neoforged.neoforge.common.damagesource.DamageContainer$Reduction type, float amount) {
        if (this.reductions == null) {
            this.reductions = new java.util.HashMap<>();
        }
        this.reductions.put(type, amount);
        this.setNewDamage(this.getNewDamage() - amount);
    }

    /** the shield block event's outcome (LivingEntityDamageContainersMixin): the damage it blocked, the shield's own */
    public void ladder$setShield(float blocked, float shield) {
        this.blockedDamage = blocked;
        this.shieldDamage = shield;
    }

    /** NeoForge 21's damage a shield blocked (the shield block event's: 0 when none blocked) */
    public float getBlockedDamage() {
        return this.blockedDamage;
    }

    public float getShieldDamage() {
        return this.shieldDamage;
    }
}
