/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import ladder.rung1206.misc.ItemHooks;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * NeoForge 21's enchanting table: the item applies the chosen enchantments (IItemExtension.applyEnchantments, ItemHooks)
 * where 20.6 makes a book an enchanted book and enchants the stack itself; the stack it gives goes in the slot.
 */
@Mixin(EnchantmentMenu.class)
abstract class EnchantmentApplyMixin {
    @Shadow
    @Final
    private Container enchantSlots;

    @WrapOperation(method = "lambda$clickMenuButton$1", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean ladder$applyEnchantments(ItemStack stack, Item book, Operation<Boolean> original, @Local List<EnchantmentInstance> enchantments,
            @Local(ordinal = 2) LocalRef<ItemStack> result) {
        ItemStack applied = ItemHooks.of(stack).applyEnchantments(stack, enchantments);
        result.set(applied);
        this.enchantSlots.setItem(0, applied);
        return false;
    }

    @WrapOperation(method = "lambda$clickMenuButton$1", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;enchant(Lnet/minecraft/world/item/enchantment/Enchantment;I)V"))
    private void ladder$appliedAlready(ItemStack stack, Enchantment enchantment, int level, Operation<Void> original) {
        // applyEnchantments enchanted it
    }
}
