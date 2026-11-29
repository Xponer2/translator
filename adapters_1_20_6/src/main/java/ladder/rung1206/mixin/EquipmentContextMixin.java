/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import ladder.rung1206.entity.EquipmentContext;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 1.20.6's own equipment slot questions in an entity's methods: asked as 1.21 asks them, of that entity (EquipmentContext) */
@Mixin(value = {Mob.class, Player.class, ArmorStand.class}, priority = 500)
abstract class EquipmentContextMixin {
    @Redirect(method = {"canTakeItem", "equipItemIfPossible", "interactAt"}, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;getEquipmentSlotForItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/EquipmentSlot;"))
    private EquipmentSlot ladder$slotOfThis(ItemStack stack) {
        return EquipmentContext.slotFor((LivingEntity) (Object) this, stack);
    }
}
