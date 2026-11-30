/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;

import ladder.rung1206.provided.DeltaTracker;
import ladder.rung1206.render.TimeAdapters;
import net.minecraft.client.Minecraft;

/**
 * 1.21's {@code Minecraft.getTimer()} on 1.20.6 (added to the class, so a mod's mixin can shadow it): the client's frame
 * time, the adapters' DeltaTracker of 1.20.6's timer. (A call takes the X row's adapter, the same tracker.)
 */
@Mixin(value = Minecraft.class, priority = 500)
abstract class MinecraftTimerMixin {
    @org.spongepowered.asm.mixin.Shadow
    @org.spongepowered.asm.mixin.Final
    private net.minecraft.client.Timer timer;

    /** 1.21's timer asks the tick length of its own ms per tick (a mod sets it: citadel's client tick rate) */
    @org.spongepowered.asm.mixin.injection.ModifyVariable(method = "getTickTargetMillis", at = @org.spongepowered.asm.mixin.injection.At("HEAD"),
            argsOnly = true)
    private float ladder$msPerTick(float msPerTick) {
        return ladder.rung1206.provided.DeltaTracker.Timer.CLIENT.msPerTick;
    }

    /** 1.21's timer fields (DeltaTracker.Timer, mods' accessors read them) after 1.20.6's timer advanced */
    @org.spongepowered.asm.mixin.injection.Inject(method = "runTick", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE",
            target = "Lnet/minecraft/client/Timer;advanceTime(J)I", shift = org.spongepowered.asm.mixin.injection.At.Shift.AFTER))
    private void ladder$timerFields(boolean renderLevel, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        ladder.rung1206.provided.DeltaTracker.Timer.CLIENT.ladder$update(this.timer.tickDelta, this.timer.partialTick,
                ((Minecraft) (Object) this).isPaused());
    }

    public DeltaTracker getTimer() {
        return TimeAdapters.getTimer((Minecraft) (Object) this);
    }
}
