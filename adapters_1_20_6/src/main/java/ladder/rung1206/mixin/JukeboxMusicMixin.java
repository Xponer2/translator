/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import ladder.rung1206.jukebox.Jukebox;
import ladder.rung1206.provided.JukeboxSong;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The client plays the song of an item with 1.21's jukebox_playable when a jukebox starts it (level event 1010), by 1.21's
 * {@code LevelRenderer.playJukeboxSong(song, pos)} (added: a mod calls it, Quark's mixin makes its ambient songs loop
 * there); 1.20.6's records play as they do.
 */
@Mixin(LevelRenderer.class)
abstract class JukeboxMusicMixin {
    @Shadow
    private ClientLevel level;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private Map<BlockPos, SoundInstance> playingRecords;

    @Shadow
    private void notifyNearbyEntities(Level level, BlockPos pos, boolean playing) {
    }

    @Inject(method = "levelEvent", at = @At("HEAD"), cancellable = true)
    private void ladder$song(int type, BlockPos pos, int data, CallbackInfo ci) {
        if (type != 1010 || this.level == null) {
            return;
        }
        Item item = Item.byId(data);
        if (item instanceof RecordItem) {
            return;
        }
        Jukebox.song(this.level.registryAccess(), new ItemStack(item)).ifPresent(song -> {
            this.playJukeboxSong(song, pos);
            ci.cancel();
        });
    }

    /** 1.21's {@code playJukeboxSong(song, pos)}: 1.20.6's streaming music of the song's sound, its description shown */
    public void playJukeboxSong(Holder<JukeboxSong> song, BlockPos pos) {
        if (this.level == null) {
            return;
        }
        SoundInstance playing = this.playingRecords.remove(pos);
        if (playing != null) {
            this.minecraft.getSoundManager().stop(playing);
        }
        JukeboxSong value = song.value();
        SimpleSoundInstance sound = SimpleSoundInstance.forRecord(value.soundEvent().value(), Vec3.atCenterOf(pos));
        this.playingRecords.put(pos, sound);
        this.minecraft.getSoundManager().play(sound);
        this.minecraft.gui.setNowPlaying(value.description());
        this.notifyNearbyEntities(this.level, pos, true);
    }
}
