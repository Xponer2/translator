/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import ladder.rung1206.render.CameraRoll;
import net.minecraft.client.Camera;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;

/**
 * NeoForge 21's camera roll on 1.20.6's camera: the field {@code roll}, setRotation(yaw, pitch, roll) (its rotation turned
 * by the roll too, in 1.20.6's own convention) and getRoll; 1.20.6's two-value setRotation is the three-value one
 * without a roll, and setup sets the rotation in 1.21's shape (its calls are the three-value ones, where the mods aim: a
 * roll of its own, do_a_barrel_roll's). The view's angles event stays where 1.20.6 posts it (GameRenderer.renderLevel):
 * it starts from the camera's roll and its result sets the camera's rotation, roll included (ClientHooksCameraMixin).
 */
@Mixin(value = Camera.class, priority = 500)
abstract class CameraRollMixin implements CameraRoll {
    private static final float LADDER$DEG = (float) (Math.PI / 180.0);

    @Shadow
    private boolean initialized;
    @Shadow
    private BlockGetter level;
    @Shadow
    private Entity entity;
    @Shadow
    private boolean detached;
    @Shadow
    private float partialTickTime;
    @Shadow
    private float xRot;
    @Shadow
    private float yRot;
    @Shadow
    private float eyeHeight;
    @Shadow
    private float eyeHeightOld;
    @Shadow
    @Final
    private Quaternionf rotation;
    @Shadow
    @Final
    private Vector3f forwards;
    @Shadow
    @Final
    private Vector3f up;
    @Shadow
    @Final
    private Vector3f left;

    /** NeoForge 21's roll of the camera (degrees) */
    public float roll;

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void move(double forwards, double up, double left);

    @Shadow
    private double getMaxZoom(double distance) {
        throw new AssertionError();
    }

    /**
     * @author ladder
     * @reason 1.21's shape of the camera's setup: its rotation set by the three-value setRotation (the mods' points)
     */
    @Overwrite
    public void setup(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTick) {
        this.initialized = true;
        this.level = level;
        this.entity = entity;
        this.detached = detached;
        this.partialTickTime = partialTick;
        // (1.21 posts the view's angles event here; 1.20.6 posts it in the level's render, where it stays)
        this.setRotation(entity.getViewYRot(partialTick), entity.getViewXRot(partialTick), 0.0F);
        this.setPosition(
                Mth.lerp((double) partialTick, entity.xo, entity.getX()),
                Mth.lerp((double) partialTick, entity.yo, entity.getY()) + (double) Mth.lerp(partialTick, this.eyeHeightOld, this.eyeHeight),
                Mth.lerp((double) partialTick, entity.zo, entity.getZ()));
        if (detached) {
            if (mirrored) {
                this.setRotation(this.yRot + 180.0F, -this.xRot, -this.roll);
            }
            float scale = entity instanceof LivingEntity living ? living.getScale() : 1.0F;
            this.move(-this.getMaxZoom(net.neoforged.neoforge.client.ClientHooks.getDetachedCameraDistance((Camera) (Object) this, mirrored, scale, 4.0) * scale), 0.0, 0.0);
        } else if (entity instanceof LivingEntity living && living.isSleeping()) {
            Direction direction = living.getBedOrientation();
            this.setRotation(direction != null ? direction.toYRot() - 180.0F : 0.0F, 0.0F);
            this.move(0.0, 0.3, 0.0);
        }
    }

    /**
     * @author ladder
     * @reason NeoForge 21: the two-value setRotation is the three-value one without a roll
     */
    @Overwrite
    protected void setRotation(float yaw, float pitch) {
        this.setRotation(yaw, pitch, 0.0F);
    }

    /** NeoForge 21's setRotation(yaw, pitch, roll): 1.20.6's rotation (its convention) turned by the roll too */
    protected void setRotation(float yaw, float pitch, float roll) {
        this.xRot = pitch;
        this.yRot = yaw;
        this.roll = roll;
        this.rotation.rotationYXZ(-yaw * LADDER$DEG, pitch * LADDER$DEG, roll * LADDER$DEG);
        this.forwards.set(0.0F, 0.0F, 1.0F).rotate(this.rotation);
        this.up.set(0.0F, 1.0F, 0.0F).rotate(this.rotation);
        this.left.set(1.0F, 0.0F, 0.0F).rotate(this.rotation);
    }

    /** NeoForge 21's getRoll() */
    public float getRoll() {
        return this.roll;
    }

    @Override
    public void ladder$setRotation(float yaw, float pitch, float roll) {
        this.setRotation(yaw, pitch, roll);
    }
}
