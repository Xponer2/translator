/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import java.util.concurrent.atomic.AtomicReference;

/** 1.21's {@code MinecraftServer.setFatalException(e)} (an X row): kept, and thrown by the server's next tick */
public final class ServerFatal {
    private static final AtomicReference<RuntimeException> FATAL = new AtomicReference<>();

    private ServerFatal() {
    }

    public static void setFatalException(RuntimeException exception) {
        FATAL.compareAndSet(null, exception);
    }

    /** the server's tick: the kept fatal exception thrown (as 1.21's tickServer does) */
    public static void rethrow() {
        RuntimeException exception = FATAL.get();
        if (exception != null) {
            throw exception;
        }
    }
}
