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
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.ImmutableList;

import ladder.rung1206.lang.LanguageComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;

/** NeoForge 21: a translation that is a component is the translated text, as it is */
@Mixin(value = TranslatableContents.class, priority = 500)
abstract class TranslatableContentsMixin {
    @Shadow
    @Final
    private String key;
    @Shadow
    private List<FormattedText> decomposedParts;

    @Inject(method = "decompose", cancellable = true, at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.PUTFIELD,
            target = "Lnet/minecraft/network/chat/contents/TranslatableContents;decomposedWith:Lnet/minecraft/locale/Language;", shift = At.Shift.AFTER))
    private void ladder$componentTranslation(CallbackInfo ci) {
        Component component = LanguageComponents.component(Language.getInstance(), this.key);
        if (component != null) {
            this.decomposedParts = ImmutableList.of(component);
            ci.cancel();
        }
    }
}
