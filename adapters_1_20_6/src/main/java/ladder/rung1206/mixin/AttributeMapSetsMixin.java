/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import ladder.rung1206.misc.AttributeSets;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

/**
 * 1.21's two sets of an attribute map on 1.20.6: attributesToSync is 1.20.6's dirty set (a mod's replacement of it, lithium's,
 * takes its place where 1.20.6 adds and reads), attributesToUpdate a set of its own that every change goes to (a mod
 * processes and clears it; 1.20.6 itself doesn't read it).
 */
@Mixin(AttributeMap.class)
abstract class AttributeMapSetsMixin implements AttributeSets {
    @Shadow
    @Final
    private Set<AttributeInstance> dirtyAttributes;

    @Unique
    private Set<AttributeInstance> ladder$sync;

    @Unique
    private Set<AttributeInstance> ladder$update = new ObjectOpenHashSet<>();

    @Redirect(method = {"onAttributeModified", "getDirtyAttributes"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/ai/attributes/AttributeMap;dirtyAttributes:Ljava/util/Set;"))
    private Set<AttributeInstance> ladder$syncSet(AttributeMap map) {
        return this.ladder$sync != null ? this.ladder$sync : this.dirtyAttributes;
    }

    @Inject(method = "onAttributeModified", at = @At("HEAD"))
    private void ladder$toUpdate(AttributeInstance instance, CallbackInfo ci) {
        this.ladder$update.add(instance);
    }

    @Override
    public Set<AttributeInstance> ladder$attributesToSync() {
        return this.ladder$sync != null ? this.ladder$sync : this.dirtyAttributes;
    }

    @Override
    public void ladder$setAttributesToSync(Set<AttributeInstance> set) {
        set.addAll(this.ladder$attributesToSync());
        this.ladder$sync = set;
    }

    @Override
    public Set<AttributeInstance> ladder$attributesToUpdate() {
        return this.ladder$update;
    }

    @Override
    public void ladder$setAttributesToUpdate(Set<AttributeInstance> set) {
        set.addAll(this.ladder$update);
        this.ladder$update = set;
    }
}
