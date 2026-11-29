/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.jukebox;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import ladder.carried_1_20_6.net.minecraft.world.item.JukeboxSongPlayer;
import ladder.rung1206.provided.JukeboxSong;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

/**
 * 1.21's {@code JukeboxBlockEntity.jukeboxSongPlayer} (the F row's getter, read for isPlaying, getSong and
 * getTicksSinceSongStarted): a view of 1.20.6's jukebox, its song the playing disc's (a 1.20.6 record's made of the
 * record). A class of its own: the carried song player is there only when a mod uses it.
 */
public final class JukeboxSongPlayers {
    private static final Map<JukeboxBlockEntity, JukeboxSongPlayer> VIEWS = Collections.synchronizedMap(new WeakHashMap<>());

    private JukeboxSongPlayers() {
    }

    /** the jukebox's ticks since its song started (JukeboxEntityMixin) */
    public interface Ticks {
        long ladder$ticksSinceSongStarted();
    }

    public static JukeboxSongPlayer songPlayer(JukeboxBlockEntity jukebox) {
        Holder<JukeboxSong> song = jukebox.isRecordPlaying() ? songOf(jukebox) : null;
        JukeboxSongPlayer view = VIEWS.get(jukebox);
        if (view == null || view.isPlaying() != (song != null) || song != null && view.getSong() != song.value()) {
            view = new JukeboxSongPlayer(() -> {
            }, jukebox.getBlockPos());
            if (song != null) {
                view.setSongWithoutPlaying(song, ((Ticks) jukebox).ladder$ticksSinceSongStarted());
            }
            VIEWS.put(jukebox, view);
        }
        return view;
    }

    private static Holder<JukeboxSong> songOf(JukeboxBlockEntity jukebox) {
        ItemStack item = jukebox.getTheItem();
        if (item.getItem() instanceof RecordItem record) {
            return Holder.direct(new JukeboxSong(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(record.getSound()), record.getDisplayName(),
                    record.getLengthInTicks() / 20.0F, record.getAnalogOutput()));
        }
        return jukebox.getLevel() == null ? null : Jukebox.song(jukebox.getLevel().registryAccess(), item).map(h -> (Holder<JukeboxSong>) h).orElse(null);
    }
}
