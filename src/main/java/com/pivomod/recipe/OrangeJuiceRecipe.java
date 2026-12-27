package com.pivomod.recipe;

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
 * Crafting orange juice and peel: 5 oranges + 1 empty bottle
 * -> 1 bottle of orange juice plus 3 orange peels left in the grid.
 * The peel is the skin, the juice is what is left inside the fruit.
 */
public class OrangeJuiceRecipe extends CustomRecipe {
    public static final int ORANGES = 5;
    public static final int PEEL_COUNT = 3;

    public OrangeJuiceRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int oranges = 0;
        int bottles = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.ORANGE)) {
                oranges += stack.getCount();
            } else if (stack.is(ModItems.EMPTY_BOTTLE) && stack.getCount() == 1) {
                bottles++;
            } else {
                return false;
            }
        }
        return oranges == ORANGES && bottles == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return new ItemStack(ModItems.ORANGE_JUICE);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).is(ModItems.ORANGE)) {
                remaining.set(i, new ItemStack(ModItems.ORANGE_PEEL, PEEL_COUNT));
                break;
            }
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= ORANGES + 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ORANGE_JUICE;
    }
}
