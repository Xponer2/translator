/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

/** NeoForge 21's camera roll on 1.20.6's camera (CameraRollMixin): its getRoll and three-value setRotation */
public interface CameraRoll {
    float getRoll();

    void ladder$setRotation(float yaw, float pitch, float roll);
}
