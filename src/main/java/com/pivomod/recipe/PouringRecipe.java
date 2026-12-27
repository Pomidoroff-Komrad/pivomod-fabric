package com.pivomod.recipe;

import com.pivomod.component.BeerData;
import com.pivomod.item.AbstractBeerContainerItem;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import com.pivomod.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Workbench pouring: one full ready bottle (500 ml) + two empty glasses
 * -> two filled glasses (250 ml each) + one empty bottle.
 * See README.md
 */
public class PouringRecipe extends CustomRecipe {
    public PouringRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isFullBottle(ItemStack stack) {
        if (!stack.is(ModItems.BEER_BOTTLE) || stack.getCount() != 1) {
            return false;
        }
        BeerData data = stack.get(ModComponents.BEER_DATA);
        return data != null && data.volumeMl() == BeerData.BOTTLE_VOLUME;
    }

    private static ItemStack findBottle(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (isFullBottle(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack bottle = ItemStack.EMPTY;
        int glasses = 0;
        long gameTime = level.getGameTime();
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.EMPTY_GLASS) && stack.getCount() == 1) {
                glasses++;
            } else if (isFullBottle(stack)) {
                // A bottle that has conditioned long enough counts as ready even if it sat in a
                // chest and never ran the inventory tick that rewrites readyAt to zero.
                if (!stack.get(ModComponents.BEER_DATA).isReady(gameTime) || !bottle.isEmpty()) {
                    return false;
                }
                bottle = stack;
            } else {
                return false;
            }
        }
        return !bottle.isEmpty() && glasses == 2;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack bottle = findBottle(input);
        if (bottle.isEmpty()) {
            return ItemStack.EMPTY;
        }
        BeerData data = bottle.get(ModComponents.BEER_DATA);
        ItemStack glass = new ItemStack(ModItems.BEER_GLASS);
        AbstractBeerContainerItem.withBeer(glass, BeerData.glass(data.style()),
                AbstractBeerContainerItem.spiceOf(bottle));
        return glass;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        ItemStack bottle = findBottle(input);
        if (bottle.isEmpty()) {
            return remaining;
        }
        BeerData data = bottle.get(ModComponents.BEER_DATA);
        boolean glassReturned = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (isFullBottle(stack)) {
                remaining.set(i, new ItemStack(ModItems.EMPTY_BOTTLE));
            } else if (stack.is(ModItems.EMPTY_GLASS) && !glassReturned) {
                glassReturned = true;
                ItemStack secondGlass = new ItemStack(ModItems.BEER_GLASS);
                AbstractBeerContainerItem.withBeer(secondGlass, BeerData.glass(data.style()),
                        AbstractBeerContainerItem.spiceOf(bottle));
                remaining.set(i, secondGlass);
            }
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.POURING;
    }
}
