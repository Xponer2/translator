/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.misc.AttributeIds;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 1.21's {@code MobEffect.addAttributeModifier(attribute, id, amount, operation)} on 1.20.6 (added beside 1.20.6's of a
 * UUID string): a mod's effect overrides it and calls super (kubejs's), its builder calls it.
 */
@Mixin(MobEffect.class)
abstract class MobEffectModifierMixin {
    public MobEffect addAttributeModifier(Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        return ((MobEffect) (Object) this).addAttributeModifier(attribute, AttributeIds.uuid(id).toString(), amount, operation);
    }
}
