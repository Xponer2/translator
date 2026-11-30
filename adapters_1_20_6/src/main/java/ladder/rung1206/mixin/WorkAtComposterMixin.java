/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import ladder.rung1206.misc.VillagerCompost;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.WorkAtComposter;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * A farmer composts what NeoForge 21 lets villagers compost: 1.20.6's seeds, and the items in its inventory whose
 * compostable has 21's villager flag (a converted mod's, CompostableFlagMixin). The list is made once per composting.
 */
@Mixin(WorkAtComposter.class)
abstract class WorkAtComposterMixin {
    @Unique
    private List<Item> ladder$compostables;

    @Inject(method = "compostItems", at = @At("HEAD"))
    private void ladder$listCompostables(ServerLevel level, Villager villager, GlobalPos pos, BlockState state, CallbackInfo ci) {
        this.ladder$compostables = null;
        SimpleContainer inventory = villager.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            @SuppressWarnings("deprecation")
            Compostable compostable = stack.isEmpty() ? null : stack.getItem().builtInRegistryHolder().getData(NeoForgeDataMaps.COMPOSTABLES);
            if (compostable != null && ((VillagerCompost) (Object) compostable).ladder$canVillagerCompost()) {
                if (this.ladder$compostables == null) {
                    this.ladder$compostables = new ArrayList<>();
                }
                if (!this.ladder$compostables.contains(stack.getItem())) {
                    this.ladder$compostables.add(stack.getItem());
                }
            }
        }
    }

    @ModifyExpressionValue(method = "compostItems", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/ai/behavior/WorkAtComposter;COMPOSTABLE_ITEMS:Ljava/util/List;"))
    private List<Item> ladder$withFlagged(List<Item> seeds) {
        if (this.ladder$compostables == null) {
            return seeds;
        }
        if (!this.ladder$compostables.containsAll(seeds)) {
            List<Item> all = new ArrayList<>(seeds);
            for (Item item : this.ladder$compostables) {
                if (!all.contains(item)) {
                    all.add(item);
                }
            }
            this.ladder$compostables = all;
        }
        return this.ladder$compostables;
    }
}
