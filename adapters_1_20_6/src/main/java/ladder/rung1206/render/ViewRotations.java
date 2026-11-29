/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.render;

import org.joml.Quaternionf;

/**
 * 1.21 makes the level's view rotation of a quaternion (Matrix4f.rotation: iris's point); 1.20.6 rotates the matrix by
 * angles (rotationXYZ). The shape patch on GameRenderer.renderLevel makes 1.20.6's angles that quaternion and rotates by
 * it: the same matrix.
 */
public final class ViewRotations {
    private ViewRotations() {
    }

    /** the rotation of Matrix4f.rotationXYZ(x, y, z) as a quaternion */
    public static Quaternionf quaternion(float x, float y, float z) {
        return new Quaternionf().rotationXYZ(x, y, z);
    }
}
