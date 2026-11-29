/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.blaze3d.vertex.PoseStack;

import ladder.rung1206.render.MapDecorationRenderers;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** NeoForge 21's renderers of map decoration types draw their decorations; 20.6 draws the rest (MapDecorationRenderers) */
@Mixin(targets = "net.minecraft.client.gui.MapRenderer$MapInstance", priority = 500)
abstract class MapRendererDecorationsMixin {
    @Shadow
    @Final
    MapRenderer this$0;

    @Shadow
    private MapItemSavedData data;

    @Redirect(method = "draw", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;getDecorations()Ljava/lang/Iterable;"))
    private Iterable<MapDecoration> ladder$customDecorations(MapItemSavedData data, PoseStack poseStack, MultiBufferSource buffers,
            boolean inItemFrame, int packedLight) {
        return MapDecorationRenderers.vanillaDecorations(data.getDecorations(), poseStack, buffers, data, this.this$0.decorationTextures,
                inItemFrame, packedLight);
    }
}
