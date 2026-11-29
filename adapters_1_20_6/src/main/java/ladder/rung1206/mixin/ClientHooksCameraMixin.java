/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import ladder.rung1206.render.CameraRoll;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * NeoForge 21's view angles of the camera: the event starts from the camera's own roll (20.6's from none) and its result
 * is the camera's rotation, roll included (21 sets it in the camera's setup; 20.6 keeps only the angles and turns the
 * view by the event's roll, which is the camera's then).
 */
@Mixin(value = ClientHooks.class, priority = 500)
abstract class ClientHooksCameraMixin {
    @ModifyArg(method = "onCameraSetup", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/client/event/ViewportEvent$ComputeCameraAngles;<init>(Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/Camera;FFFF)V"),
            index = 5)
    private static float ladder$cameraRoll(float roll, @Local(argsOnly = true) Camera camera) {
        return ((CameraRoll) camera).getRoll();
    }

    @Inject(method = "onCameraSetup", at = @At("RETURN"))
    private static void ladder$cameraRotation(GameRenderer renderer, Camera camera, float partialTick,
            CallbackInfoReturnable<ViewportEvent.ComputeCameraAngles> cir) {
        ViewportEvent.ComputeCameraAngles event = cir.getReturnValue();
        ((CameraRoll) camera).ladder$setRotation(event.getYaw(), event.getPitch(), event.getRoll());
    }
}
