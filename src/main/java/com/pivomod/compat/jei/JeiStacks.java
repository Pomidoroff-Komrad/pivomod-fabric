package com.pivomod.compat.jei;

import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.component.WortData;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** Item stacks with components used in JEI recipe displays. */
final class JeiStacks {
    private JeiStacks() {
    }

    private static ItemStack of(Item item, int count) {
        return new ItemStack(item, count);
    }

    static ItemStack wortBucket() {
        return wortBucket(BeerStyles.GRAIN_PALE_MALT);
    }

    static ItemStack wortBucket(ResourceLocation grain) {
        ItemStack stack = of(ModItems.WORT_BUCKET, 1);
        stack.set(ModComponents.WORT_DATA, WortData.of(grain, 1));
        return stack;
    }

    static ItemStack cooledWortBucket() {
        return cooledWortBucket(BeerStyles.GRAIN_PALE_MALT, 2, null);
    }

    static ItemStack cooledWortBucket(ResourceLocation grain, int hops, @Nullable ResourceLocation spice) {
        ItemStack stack = of(ModItems.COOLED_WORT_BUCKET, 1);
        stack.set(ModComponents.HOPPED_WORT_DATA, hoppedWort(grain, hops, spice));
        return stack;
    }

    /** Hop schedule used by the kettle: 3 cones = 2 early + 1 late, 2 cones = 1 early + 1 late. */
    private static HoppedWortData hoppedWort(ResourceLocation grain, int hops, @Nullable ResourceLocation spice) {
        int early = hops >= 3 ? 2 : (hops >= 1 ? 1 : 0);
        int late = hops >= 2 ? 1 : 0;
        return new HoppedWortData(
                Map.of(grain, 1),
                early == 0 ? Map.of() : Map.of(BeerStyles.HOP_HOPS, early),
                late == 0 ? Map.of() : Map.of(BeerStyles.HOP_HOPS, late),
                spice == null ? Map.of() : Map.of(spice, 1));
    }

    static ItemStack greenBeerBucket(boolean bottom) {
        return greenBeerBucket(bottom, false, 2, null);
    }

    static ItemStack greenBeerBucket(boolean bottom, boolean juice, @Nullable ResourceLocation spice) {
        return greenBeerBucket(bottom, juice, 2, spice);
    }

    static ItemStack greenBeerBucket(boolean bottom, boolean juice, int hops, @Nullable ResourceLocation spice) {
        ItemStack stack = of(ModItems.GREEN_BEER_BUCKET, 1);
        stack.set(ModComponents.GREEN_BEER_DATA,
                new GreenBeerData(hoppedWort(BeerStyles.GRAIN_PALE_MALT, hops, spice), false, bottom, juice));
        return stack;
    }

    static ItemStack bottle(ResourceLocation style, int count) {
        return bottle(style, count, null);
    }

    static ItemStack bottle(ResourceLocation style, int count, @Nullable ResourceLocation spice) {
        ItemStack stack = of(ModItems.BEER_BOTTLE, count);
        stack.set(ModComponents.BEER_DATA, BeerData.fresh(style));
        if (spice != null) {
            stack.set(ModComponents.BEER_SPICE, spice);
        }
        return stack;
    }

    static ItemStack glass(ResourceLocation style, int count) {
        return glass(style, count, null);
    }

    static ItemStack glass(ResourceLocation style, int count, @Nullable ResourceLocation spice) {
        ItemStack stack = of(ModItems.BEER_GLASS, count);
        stack.set(ModComponents.BEER_DATA, BeerData.glass(style));
        if (spice != null) {
            stack.set(ModComponents.BEER_SPICE, spice);
        }
        return stack;
    }
}
