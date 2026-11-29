/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import org.joml.Quaternionf;

import net.minecraft.client.Camera;
import net.minecraft.client.particle.SingleQuadParticle;

/**
 * 1.21's camera rotation, its convention: 1.21 turns the camera's rotation half a turn about Y from 1.20.6's (1.21's
 * rotationYXZ(pi - yaw, -pitch, -roll) is 1.20.6's rotationYXZ(-yaw, pitch, roll) times a half turn about Y), and draws
 * a particle's quad with its corners mirrored to match. The mods' code is 1.21's: it gets 1.21's rotation (X rows), the
 * game's own 1.20.6 code keeps 1.20.6's.
 */
public final class ParticleRotations {
    /** a half turn about Y (x, y, z, w) */
    private static final Quaternionf HALF_TURN_Y = new Quaternionf(0.0F, 1.0F, 0.0F, 0.0F);

    private ParticleRotations() {
    }

    /** 1.20.6's rotation as 1.21's (in place) */
    public static Quaternionf upper(Quaternionf lower) {
        return lower.mul(HALF_TURN_Y);
    }

    /** 1.21's {@code camera.rotation()} (a copy in 1.21's convention) */
    public static Quaternionf cameraRotation(Camera camera) {
        return upper(new Quaternionf(camera.rotation()));
    }

    /** whether a facing mode is 1.20.6's own (its rotation 1.20.6's); a mod's own mode gives 1.21's */
    public static boolean lowerMode(SingleQuadParticle.FacingCameraMode mode) {
        return mode == SingleQuadParticle.FacingCameraMode.LOOKAT_XYZ || mode == SingleQuadParticle.FacingCameraMode.LOOKAT_Y;
    }

    /** 1.21's {@code mode.setRotation(rotation, camera, partialTick)}: 1.21's rotation */
    public static void setRotation(SingleQuadParticle.FacingCameraMode mode, Quaternionf rotation, Camera camera, float partialTick) {
        mode.setRotation(rotation, camera, partialTick);
        if (lowerMode(mode)) {
            upper(rotation);
        }
    }
}
