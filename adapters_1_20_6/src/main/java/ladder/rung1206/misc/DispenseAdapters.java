/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** 1.21's dispenser helpers on 1.20.6 */
public final class DispenseAdapters {
    /** the shears a dispenser is using (1.21 hands them to tryShearLivingEntity; 1.20.6 keeps them in execute) */
    private static final ThreadLocal<ItemStack> SHEARS = new ThreadLocal<>();

    private DispenseAdapters() {
    }

    /** ShearsDispenseItemBehaviorMixin: the shears of the dispense in progress (none: null) */
    public static void setShears(ItemStack shears) {
        if (shears == null) {
            SHEARS.remove();
        } else {
            SHEARS.set(shears);
        }
    }

    /** 1.21's shears argument of tryShearLivingEntity (an A row's plan): the dispensed stack, or none */
    public static ItemStack shears() {
        ItemStack shears = SHEARS.get();
        return shears == null ? ItemStack.EMPTY : shears;
    }

    /**
     * 1.21's {@code behavior.consumeWithRemainder(source, stack, remainder)}: one of the stack used up; the remainder is
     * the result when the stack is gone, else it goes into the dispenser (or out of it when full), as 1.20.6's bucket does
     */
    public static ItemStack consumeWithRemainder(DefaultDispenseItemBehavior behavior, BlockSource source, ItemStack stack, ItemStack remainder) {
        stack.shrink(1);
        if (stack.isEmpty()) {
            return remainder;
        }
        if (source.blockEntity().addItem(remainder) < 0) {
            Direction direction = source.state().getValue(DispenserBlock.FACING);
            DefaultDispenseItemBehavior.spawnItem(source.level(), remainder, 6, direction, DispenserBlock.getDispensePosition(source));
            source.level().levelEvent(1000, source.pos(), 0);
            source.level().levelEvent(2000, source.pos(), direction.get3DDataValue());
        }
        return stack;
    }
}
