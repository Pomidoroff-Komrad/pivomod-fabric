package com.pivomod.registry;

import com.pivomod.Pivomod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.recipe.OrangeJuiceRecipe;
import com.pivomod.recipe.PouringRecipe;
import com.pivomod.recipe.RadlerRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public final class ModRecipes {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    public static final RecipeSerializer<PouringRecipe> POURING =
            Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Pivomod.id("pouring"), new SimpleCraftingRecipeSerializer<>(PouringRecipe::new));

    public static final RecipeSerializer<OrangeJuiceRecipe> ORANGE_JUICE =
            Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Pivomod.id("orange_juice"), new SimpleCraftingRecipeSerializer<>(OrangeJuiceRecipe::new));

    public static final RecipeSerializer<RadlerRecipe> RADLER =
            Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Pivomod.id("radler"), new SimpleCraftingRecipeSerializer<>(RadlerRecipe::new));

    private ModRecipes() {
    }
}
