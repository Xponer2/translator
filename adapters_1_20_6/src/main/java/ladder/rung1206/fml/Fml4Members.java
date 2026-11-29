/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.fml;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.core.io.WritingMode;

import net.neoforged.fml.config.ConfigFileTypeHandler;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.IConfigEvent;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

/**
 * FML 4's config members that mods reach by reflection, on FML 3 (ReflectionShims finds them by name: {@code
 * <class>$<member>}, the receiver first for an instance member). FML 3 keeps a config's data in its ModConfig (set by its
 * package's setConfigData, which hands it to the spec: 20.6's ModConfigSpec corrects it there and saves a file) and
 * posts a config event through the event itself.
 */
public final class Fml4Members {
    /** FML 4's config locks, one per mod (its ConfigTracker's locksByMod) */
    private static final Map<String, ReentrantLock> LOCKS = new ConcurrentHashMap<>();

    /** the marker of FML 4's field ModConfig.lock (its value: ModConfig$lock(config)) */
    static Object ModConfig$lock;

    private static volatile Method setConfigData;

    private Fml4Members() {
    }

    /** a marker field's value for the receiver */
    static Object value(Field field, Object receiver) {
        if (field.getName().equals("ModConfig$lock")) {
            return ModConfig$lock((ModConfig) receiver);
        }
        throw new IllegalStateException("no value of FML 4's " + field.getName());
    }

    /** FML 4's {@code config.lock}: the lock of the config's mod */
    public static Lock ModConfig$lock(ModConfig config) {
        return LOCKS.computeIfAbsent(config.getModId(), id -> new ReentrantLock());
    }

    /**
     * FML 4's {@code ConfigTracker.loadConfig(config, path, eventConstructor)}: the file read (made from the defaults when
     * missing, remade when unreadable, corrected when wrong), the config's data, the event. A loading at the config's own
     * place is FML 3's own (openConfig: read, corrected by the spec, Loading posted).
     */
    public static void ConfigTracker$loadConfig(ModConfig config, Path path, Function<ModConfig, ?> eventConstructor) {
        Lock lock = ModConfig$lock(config);
        lock.lock();
        try {
            Object event = eventConstructor.apply(config);
            Path base = baseOf(path, config.getFileName());
            if (base != null && event instanceof ModConfigEvent.Loading) {
                ConfigTracker.INSTANCE.openConfig(config, base, null);
                return;
            }
            CommentedFileConfig data = base != null ? ConfigFileTypeHandler.TOML.reader(base).apply(config) : open(path);
            setConfigData(config, data);
            post(event);
        } finally {
            lock.unlock();
        }
    }

    /**
     * FML 4's {@code config.setConfig(loadedConfig, eventConstructor)}: the data (none: null), the event. (The loaded config
     * is a LoadedConfig4, typed Object here: this class's methods are listed by reflection, which mustn't touch it.)
     */
    public static void ModConfig$setConfig(ModConfig config, Object loaded, Function<ModConfig, ?> eventConstructor) {
        Lock lock = ModConfig$lock(config);
        lock.lock();
        try {
            setConfigData(config, loaded == null ? null : ((LoadedConfig4) loaded).config());
            post(eventConstructor.apply(config));
        } finally {
            lock.unlock();
        }
    }

    /** the folder a config's file name is resolved in to make this path (null: the path isn't the file name's) */
    static Path baseOf(Path path, String fileName) {
        Path name = path.getFileSystem().getPath(fileName);
        if (!path.endsWith(name)) {
            return null;
        }
        Path base = path;
        for (int i = 0; i < name.getNameCount(); i++) {
            base = base.getParent();
        }
        return base;
    }

    /** a config file elsewhere (FML 3's reader takes its config's own name), as FML 3 opens one */
    private static CommentedFileConfig open(Path path) {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        CommentedFileConfig data = CommentedFileConfig.builder(path).sync().preserveInsertionOrder().autosave()
                .onFileNotFound(FileNotFoundAction.CREATE_EMPTY).writingMode(WritingMode.REPLACE).build();
        data.load();
        return data;
    }

    /** FML 3's {@code config.setConfigData(data)} (its package's): the data kept and handed to the spec */
    static void setConfigData(ModConfig config, CommentedConfig data) {
        try {
            Method method = setConfigData;
            if (method == null) {
                method = ModConfig.class.getDeclaredMethod("setConfigData", CommentedConfig.class);
                method.setAccessible(true);
                setConfigData = method;
            }
            method.invoke(config, data);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("FML 3's ModConfig.setConfigData", e);
        }
    }

    /** a config event posted as FML 3 posts one (to its mod's bus) */
    static void post(Object event) {
        if (event instanceof IConfigEvent configEvent) {
            configEvent.post();
        }
    }
}
