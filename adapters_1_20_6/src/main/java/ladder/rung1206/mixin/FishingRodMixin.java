/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import ladder.rung1206.enchantment.AddedEnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 1.20.6's fishing rod asks 1.21's getFishingTimeReduction and getFishingLuckBonus (shape patches), so the mods' points
 * in them (artifacts') see the game's fishing. The values are 1.20.6's: lure's level (1.21's seconds over five), luck.
 */
@Mixin(FishingRodItem.class)
abstract class FishingRodMixin {
    @Redirect(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getFishingSpeedBonus(Lnet/minecraft/world/item/ItemStack;)I"))
    private int ladder$lure(ItemStack rod, Level level, Player player, InteractionHand hand) {
        return level instanceof ServerLevel server ? (int) (AddedEnchantmentHelper.getFishingTimeReduction(server, rod, player) / 5.0F)
                : net.minecraft.world.item.enchantment.EnchantmentHelper.getFishingSpeedBonus(rod);
    }

    @Redirect(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getFishingLuckBonus(Lnet/minecraft/world/item/ItemStack;)I"))
    private int ladder$luck(ItemStack rod, Level level, Player player, InteractionHand hand) {
        return level instanceof ServerLevel server ? AddedEnchantmentHelper.getFishingLuckBonus(server, rod, player)
                : net.minecraft.world.item.enchantment.EnchantmentHelper.getFishingLuckBonus(rod);
    }
}
