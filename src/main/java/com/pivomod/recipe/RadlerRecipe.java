package com.pivomod.recipe;

import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.item.AbstractBeerContainerItem;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import com.pivomod.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Radler: one chilled bottle of pale ale or pale lager + one bottle of orange juice
 * -> two bottles of ready-to-drink radler (2 x 500 ml).
 */
public class RadlerRecipe extends CustomRecipe {
    public RadlerRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isPaleBeerBottle(ItemStack stack) {
        if (!stack.is(ModItems.BEER_BOTTLE) || stack.getCount() != 1) {
            return false;
        }
        BeerData data = stack.get(ModComponents.BEER_DATA);
        return data != null && data.volumeMl() == BeerData.BOTTLE_VOLUME
                && (data.style().equals(BeerStyles.PALE_ALE_ID) || data.style().equals(BeerStyles.PALE_LAGER_ID));
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int beers = 0;
        int juices = 0;
        long gameTime = level.getGameTime();
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (isPaleBeerBottle(stack)) {
                // Ready by the world clock, even if the bottle never ticked in a player inventory.
                if (!stack.get(ModComponents.BEER_DATA).isReady(gameTime)) {
                    return false;
                }
                beers++;
            } else if (stack.is(ModItems.ORANGE_JUICE) && stack.getCount() == 1) {
                juices++;
            } else {
                return false;
            }
        }
        return beers == 1 && juices == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        // Keep the spice of the pale ale or lager: coriander radler stays lighter, juniper darker.
        ResourceLocation spice = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (isPaleBeerBottle(stack)) {
                spice = AbstractBeerContainerItem.spiceOf(stack);
                break;
            }
        }
        ItemStack result = new ItemStack(ModItems.BEER_BOTTLE, 2);
        return AbstractBeerContainerItem.withBeer(result, BeerData.fresh(BeerStyles.RADLER_ID), spice);
    }

    /**
     * Both bottles are reused for the two radler bottles, so no empty bottle or other container
     * may stay behind (the orange juice item has an empty bottle as its crafting remainder).
     */
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.RADLER;
    }
}
