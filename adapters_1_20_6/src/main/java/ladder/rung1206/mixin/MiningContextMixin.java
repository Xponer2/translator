/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ladder.rung1206.misc.MiningContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;

/** The player breaking a block, for NeoForge 21's getExpDrop of a breaker and a tool (MiningContext). */
@Mixin(ServerPlayerGameMode.class)
abstract class MiningContextMixin {
    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void ladder$mining(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MiningContext.begin(this.player);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void ladder$mined(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MiningContext.end();
    }
}
