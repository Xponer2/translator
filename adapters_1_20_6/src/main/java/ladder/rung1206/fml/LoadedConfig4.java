/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.fml;

import java.nio.file.Path;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;

import ladder.carried_1_20_6.net.neoforged.fml.config.IConfigSpec$ILoadedConfig;
import net.neoforged.fml.config.IConfigEvent;
import net.neoforged.fml.config.ModConfig;

/**
 * FML 4's {@code LoadedConfig(config, path, modConfig)} (a package-private record a mod makes by reflection: Class.forName
 * of its name gives this class) on FML 3. Data with a file is held as FML 3 holds a file's (a file config at that path,
 * the values copied in), so FML 3's save of the ModConfig writes it too; save() writes it and posts Reloading, as FML 4's.
 */
public final class LoadedConfig4 implements IConfigSpec$ILoadedConfig {
    private final CommentedConfig config;
    private final Path path;
    private final ModConfig modConfig;

    public LoadedConfig4(CommentedConfig config, Path path, ModConfig modConfig) {
        this.path = path;
        this.modConfig = modConfig;
        if (path == null || config instanceof CommentedFileConfig) {
            this.config = config;
        } else {
            CommentedFileConfig file = CommentedFileConfig.builder(path).sync().preserveInsertionOrder().writingMode(WritingMode.REPLACE).build();
            file.putAll(config);
            file.putAllComments(config);
            this.config = file;
        }
    }

    @Override
    public CommentedConfig config() {
        return this.config;
    }

    public Path path() {
        return this.path;
    }

    public ModConfig modConfig() {
        return this.modConfig;
    }

    @Override
    public void save() {
        if (this.config instanceof CommentedFileConfig file) {
            file.save();
        }
        java.util.concurrent.locks.Lock lock = Fml4Members.ModConfig$lock(this.modConfig);
        lock.lock();
        try {
            IConfigEvent.reloading(this.modConfig).post();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public String toString() {
        return "LoadedConfig[config=" + this.config + ", path=" + this.path + ", modConfig=" + this.modConfig + "]";
    }
}
