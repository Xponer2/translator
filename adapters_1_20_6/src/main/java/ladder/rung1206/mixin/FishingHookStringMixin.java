/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.util.Mth;

/** 1.21's fishing line vertex sets its colour packed (polytone recolours it there); 1.20.6's by channels: the same black */
@Mixin(value = FishingHookRenderer.class, priority = 500)
abstract class FishingHookStringMixin {
    /**
     * @author ladder
     * @reason 1.21's shape of a fishing line vertex: one packed colour (the mods' point)
     */
    @Overwrite
    private static void stringVertex(float x, float y, float z, VertexConsumer consumer, PoseStack.Pose pose, float from, float to) {
        float f = x * from;
        float f1 = y * (from * from + from) * 0.5F + 0.25F;
        float f2 = z * from;
        float f3 = x * to - f;
        float f4 = y * (to * to + to) * 0.5F + 0.25F - f1;
        float f5 = z * to - f2;
        float f6 = Mth.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
        f3 /= f6;
        f4 /= f6;
        f5 /= f6;
        consumer.vertex(pose, f, f1, f2).color(-16777216).normal(pose, f3, f4, f5).endVertex();
    }
}
