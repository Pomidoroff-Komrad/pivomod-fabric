package com.pivomod.compat.jei;

import com.pivomod.Pivomod;
import com.pivomod.beer.BeerStyles;
import com.pivomod.compat.jei.JeiRecipes.BoilingRecipe;
import com.pivomod.compat.jei.JeiRecipes.BottlingRecipe;
import com.pivomod.compat.jei.JeiRecipes.FermentingRecipe;
import com.pivomod.compat.jei.JeiRecipes.MaltingRecipe;
import com.pivomod.compat.jei.JeiRecipes.MashingRecipe;
import com.pivomod.component.BeerData;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;

/**
 * Optional JEI integration: brewing process categories. Only loaded when JEI is present.
 * The plugin is isolated in this package and only touches the JEI API.
 */
@JeiPlugin
public class PivomodJeiPlugin implements IModPlugin {
    public static final RecipeType<MaltingRecipe> MALTING = RecipeType.create(Pivomod.MOD_ID, "malting", MaltingRecipe.class);
    public static final RecipeType<MashingRecipe> MASHING = RecipeType.create(Pivomod.MOD_ID, "mashing", MashingRecipe.class);
    public static final RecipeType<BoilingRecipe> BOILING = RecipeType.create(Pivomod.MOD_ID, "boiling", BoilingRecipe.class);
    public static final RecipeType<FermentingRecipe> FERMENTING = RecipeType.create(Pivomod.MOD_ID, "fermenting", FermentingRecipe.class);
    public static final RecipeType<BottlingRecipe> BOTTLING = RecipeType.create(Pivomod.MOD_ID, "bottling", BottlingRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return Pivomod.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new MaltingCategory(guiHelper),
                new MashingCategory(guiHelper),
                new BoilingCategory(guiHelper),
                new FermentingCategory(guiHelper),
                new BottlingCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MALTING, List.of(new MaltingRecipe(1), new MaltingRecipe(8)));
        registration.addRecipes(MASHING, List.of(new MashingRecipe()));
        registration.addRecipes(BOILING, List.of(
                new BoilingRecipe(true, null),
                new BoilingRecipe(false, null),
                new BoilingRecipe(true, "coriander"),
                new BoilingRecipe(true, "orange_peel"),
                new BoilingRecipe(true, "juniper_berries")));
        registration.addRecipes(FERMENTING, List.of(new FermentingRecipe(false), new FermentingRecipe(true)));
        registration.addRecipes(BOTTLING, List.of(
                new BottlingRecipe(false, false), new BottlingRecipe(false, true),
                new BottlingRecipe(true, false), new BottlingRecipe(true, true)));

        registration.addIngredientInfo(JeiStacks.bottle(BeerStyles.PALE_ALE_ID, 1), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.pale_ale"));
        registration.addIngredientInfo(List.of(
                new ItemStack(ModItems.CORIANDER),
                new ItemStack(ModItems.ORANGE_PEEL),
                new ItemStack(ModItems.JUNIPER_BERRIES)
        ), VanillaTypes.ITEM_STACK, Component.translatable("jei.pivomod.info.spice"));
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        // Distinguishes the bottles and glasses by style, volume and conditioning in the item list.
        ISubtypeInterpreter<ItemStack> beer = new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                BeerData data = stack.get(ModComponents.BEER_DATA);
                if (data == null) {
                    return "default";
                }
                net.minecraft.resources.ResourceLocation spice = stack.get(ModComponents.BEER_SPICE);
                return data.style() + "/" + data.volumeMl() + (data.readyAt() > 0L ? "/young" : "")
                        + (spice != null ? "/" + spice : "");
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return String.valueOf(getSubtypeData(stack, context));
            }
        };
        registration.registerSubtypeInterpreter(ModItems.BEER_BOTTLE, beer);
        registration.registerSubtypeInterpreter(ModItems.BEER_GLASS, beer);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(catalyst(ModItems.MALTHOUSE), MALTING);
        registration.addRecipeCatalyst(catalyst(ModItems.MASH_TUN), MASHING);
        registration.addRecipeCatalyst(catalyst(ModItems.KETTLE), BOILING);
        registration.addRecipeCatalyst(catalyst(ModItems.FERMENTER), FERMENTING);
        registration.addRecipeCatalyst(catalyst(ModItems.BOTTLING_TABLE), BOTTLING);
    }

    private static ItemStack catalyst(ItemLike item) {
        return new ItemStack(item);
    }
}
