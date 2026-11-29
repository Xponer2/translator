/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;

import ladder.rung1206.client.TooltipAdapters;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.client.ClientHooks;

/**
 * NeoForge 21's gathering hands the caller's own elements to the event (a listener's edits are the caller's list's);
 * when 1.21's gatherTooltipComponentsFromElements goes through 20.6's gatherTooltipComponents (TooltipAdapters), the
 * event gets that list in place of the copy 20.6 makes of the same elements.
 */
@Mixin(value = ClientHooks.class, priority = 500)
abstract class ClientHooksTooltipElementsMixin {
    @ModifyArg(method = "gatherTooltipComponents(Lnet/minecraft/world/item/ItemStack;Ljava/util/List;Ljava/util/Optional;IIILnet/minecraft/client/gui/Font;)Ljava/util/List;",
            at = @At(value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/event/RenderTooltipEvent$GatherComponents;<init>(Lnet/minecraft/world/item/ItemStack;IILjava/util/List;I)V"),
            index = 3)
    private static List<Either<FormattedText, TooltipComponent>> ladder$callerElements(List<Either<FormattedText, TooltipComponent>> made,
            @Local(argsOnly = true) List<? extends FormattedText> texts) {
        return TooltipAdapters.eventElements(texts, made);
    }
}
