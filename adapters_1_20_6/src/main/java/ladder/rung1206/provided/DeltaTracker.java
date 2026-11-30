/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.provided;

/**
 * 1.21's {@code DeltaTracker} (the frame's time: delta ticks, partial tick). On 1.20.6 the client's own comes from its
 * Minecraft (ladder.rung1206.render.TimeAdapters.TIMER); where 1.20.6 passes only a partial tick, a tracker of that
 * partial tick whose deltas are the client timer's.
 */
public interface DeltaTracker {
    DeltaTracker ZERO = new DefaultValue(0.0F);
    DeltaTracker ONE = new DefaultValue(1.0F);

    float getGameTimeDeltaTicks();

    float getGameTimeDeltaPartialTick(boolean runsNormally);

    float getRealtimeDeltaTicks();

    /** 1.21's {@code DeltaTracker.DefaultValue}: the same value for all three */
    class DefaultValue implements DeltaTracker {
        private final float value;

        public DefaultValue(float value) {
            this.value = value;
        }

        @Override
        public float getGameTimeDeltaTicks() {
            return this.value;
        }

        @Override
        public float getGameTimeDeltaPartialTick(boolean runsNormally) {
            return this.value;
        }

        @Override
        public float getRealtimeDeltaTicks() {
            return this.value;
        }
    }

    /** the client's timer, set by the adapters on the client (none on a server: no frames there) */
    final class Client {
        public static volatile DeltaTracker timer;

        private Client() {
        }
    }

    /** a partial tick 1.20.6 passes; the deltas are the client timer's */
    record PartialTick(float partialTick) implements DeltaTracker {
        @Override
        public float getGameTimeDeltaTicks() {
            DeltaTracker timer = Client.timer;
            return timer == null ? 1.0F : timer.getGameTimeDeltaTicks();
        }

        @Override
        public float getGameTimeDeltaPartialTick(boolean runsNormally) {
            return this.partialTick;
        }

        @Override
        public float getRealtimeDeltaTicks() {
            DeltaTracker timer = Client.timer;
            return timer == null ? 1.0F : timer.getRealtimeDeltaTicks();
        }
    }

    /**
     * 1.21's {@code DeltaTracker.Timer}, the client's frame timer (a mod reads Minecraft.timer through its accessor): the
     * client's values, as the adapters' DeltaTracker gives them; 1.20.6's own timer advances itself
     */
    class Timer implements DeltaTracker {
        public static final Timer CLIENT = new Timer();

        // 1.21's fields of the timer (mods read them through accessors: create's and ponder's deltaTickResidual), the
        // client's 1.20.6 timer's after each of its advances (MinecraftTimerMixin)
        public float deltaTicks;
        public float deltaTickResidual;
        public float realtimeDeltaTicks;
        public float pausedDeltaTickResidual;
        /** 1.21's ms per tick, the floor of the client's tick length (citadel sets it): 1.20.6's timer asks it (MinecraftTimerMixin) */
        public float msPerTick = 50.0F;

        /** the client's 1.20.6 timer advanced: its values as 1.21's fields */
        public void ladder$update(float tickDelta, float partialTick, boolean paused) {
            this.deltaTicks = tickDelta;
            this.realtimeDeltaTicks = tickDelta;
            if (!paused) {
                this.deltaTickResidual = partialTick;
            } else {
                this.pausedDeltaTickResidual = partialTick;
            }
        }

        @Override
        public float getGameTimeDeltaTicks() {
            return ladder.rung1206.render.TimeAdapters.TIMER.getGameTimeDeltaTicks();
        }

        @Override
        public float getGameTimeDeltaPartialTick(boolean runsNormally) {
            return ladder.rung1206.render.TimeAdapters.TIMER.getGameTimeDeltaPartialTick(runsNormally);
        }

        @Override
        public float getRealtimeDeltaTicks() {
            return ladder.rung1206.render.TimeAdapters.TIMER.getRealtimeDeltaTicks();
        }
    }
}
