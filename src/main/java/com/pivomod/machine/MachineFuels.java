package com.pivomod.machine;

import com.pivomod.Pivomod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Machine fuel: coal / charcoal burn for 1600 ticks, logs for 600 ticks. Lava and anything
 * else is rejected. See README.md
 */
public final class MachineFuels {
    public static final TagKey<Item> MACHINE_FUEL = TagKey.create(Registries.ITEM, Pivomod.id("machine_fuel"));
    public static final int COAL_TICKS = 1600;
    public static final int LOG_TICKS = 600;

    private MachineFuels() {
    }

    public static int burnTicks(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(MACHINE_FUEL)) {
            return 0;
        }
        Item item = stack.getItem();
        if (item == Items.COAL || item == Items.CHARCOAL) {
            return COAL_TICKS;
        }
        if (stack.is(ItemTags.LOGS)) {
            return LOG_TICKS;
        }
        return 0;
    }

    public static boolean isValidFuel(ItemStack stack) {
        return burnTicks(stack) > 0;
    }
}
