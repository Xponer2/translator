/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** 1.21's ender pearl plays its teleport sound in its own playSound(level, position) (sounds' point); 1.20.6 inline */
@Mixin(value = ThrownEnderpearl.class, priority = 500)
abstract class ThrownEnderpearlSoundMixin {
    /** 1.21's playSound(level, position): the teleport sound there */
    private void playSound(Level level, Vec3 position) {
        level.playSound(null, position.x, position.y, position.z, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS);
    }

    @Redirect(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"))
    private void ladder$teleportSound(Level level, Player player, double x, double y, double z, SoundEvent sound, SoundSource source) {
        if (player == null && sound == SoundEvents.PLAYER_TELEPORT && source == SoundSource.PLAYERS) {
            this.playSound(level, new Vec3(x, y, z));
        } else {
            level.playSound(player, x, y, z, sound, source);
        }
    }
}
