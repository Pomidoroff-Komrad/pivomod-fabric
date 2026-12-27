package com.pivomod.compat.jei;

import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.component.WortData;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/** Item stacks with components used in JEI recipe displays. */
final class JeiStacks {
    private JeiStacks() {
    }

    private static ItemStack of(Item item, int count) {
        return new ItemStack(item, count);
    }

    static ItemStack wortBucket() {
        ItemStack stack = of(ModItems.WORT_BUCKET, 1);
        stack.set(ModComponents.WORT_DATA, WortData.of(BeerStyles.GRAIN_PALE_MALT, 1));
        return stack;
    }

    static ItemStack cooledWortBucket() {
        ItemStack stack = of(ModItems.COOLED_WORT_BUCKET, 1);
        stack.set(ModComponents.HOPPED_WORT_DATA, sampleWort());
        return stack;
    }

    static ItemStack greenBeerBucket(boolean bottom) {
        ItemStack stack = of(ModItems.GREEN_BEER_BUCKET, 1);
        stack.set(ModComponents.GREEN_BEER_DATA, new GreenBeerData(sampleWort(), false, bottom));
        return stack;
    }

    private static HoppedWortData sampleWort() {
        return new HoppedWortData(
                Map.of(BeerStyles.GRAIN_PALE_MALT, 1),
                Map.of(BeerStyles.HOP_HOPS, 1),
                Map.of(BeerStyles.HOP_HOPS, 1));
    }

    static ItemStack bottle(net.minecraft.resources.ResourceLocation style, int count) {
        ItemStack stack = of(ModItems.BEER_BOTTLE, count);
        stack.set(ModComponents.BEER_DATA, BeerData.fresh(style));
        return stack;
    }

    static ItemStack glass(net.minecraft.resources.ResourceLocation style, int count) {
        ItemStack stack = of(ModItems.BEER_GLASS, count);
        stack.set(ModComponents.BEER_DATA, BeerData.glass(style));
        return stack;
    }
}
