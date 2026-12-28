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
    public static final RecipeType<BottlingRecipe> POURING = RecipeType.create(Pivomod.MOD_ID, "pouring", BottlingRecipe.class);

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
                new BottlingCategory(guiHelper),
                new PouringCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MALTING, List.of(
                new MaltingRecipe(1, "pale"), new MaltingRecipe(8, "pale"),
                new MaltingRecipe(1, "dark"), new MaltingRecipe(8, "dark"),
                new MaltingRecipe(1, "roasted"), new MaltingRecipe(8, "roasted")));
        registration.addRecipes(MASHING, List.of(
                new MashingRecipe("pale"), new MashingRecipe("dark"), new MashingRecipe("roasted")));
        registration.addRecipes(BOILING, List.of(
                new BoilingRecipe(2, "pale", null),
                new BoilingRecipe(3, "pale", null),
                new BoilingRecipe(2, "roasted", null),
                new BoilingRecipe(0, "pale", null),
                new BoilingRecipe(2, "pale", "coriander"),
                new BoilingRecipe(2, "pale", "orange_peel"),
                new BoilingRecipe(2, "pale", "juniper_berries")));
        registration.addRecipes(FERMENTING, List.of(
                new FermentingRecipe(false, false, 2), new FermentingRecipe(true, false, 2),
                new FermentingRecipe(false, true, 2), new FermentingRecipe(true, true, 2),
                new FermentingRecipe(false, false, 3), new FermentingRecipe(true, false, 3)));
        registration.addRecipes(BOTTLING, List.of(
                new BottlingRecipe(false, false, false), new BottlingRecipe(false, true, false),
                new BottlingRecipe(false, false, true), new BottlingRecipe(false, true, true)));
        registration.addRecipes(POURING, List.of(
                new BottlingRecipe(true, false, false), new BottlingRecipe(true, true, false)));

        registration.addIngredientInfo(JeiStacks.bottle(BeerStyles.PALE_ALE_ID, 1), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.pale_ale"));
        registration.addIngredientInfo(JeiStacks.bottle(BeerStyles.IPA_ID, 1), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.ipa"));
        registration.addIngredientInfo(JeiStacks.bottle(BeerStyles.STOUT_ID, 1), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.stout"));
        registration.addIngredientInfo(JeiStacks.bottle(BeerStyles.ORANGE_BEER_ID, 1), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.orange_beer"));
        registration.addIngredientInfo(JeiStacks.bottle(BeerStyles.RADLER_ID, 1), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.radler"));
        registration.addIngredientInfo(new ItemStack(ModItems.ORANGE_JUICE), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.orange_juice"));
        registration.addIngredientInfo(List.of(new ItemStack(ModItems.DARK_MALT), new ItemStack(ModItems.CRUSHED_DARK_MALT)),
                VanillaTypes.ITEM_STACK, Component.translatable("jei.pivomod.info.dark_malt"));
        registration.addIngredientInfo(List.of(new ItemStack(ModItems.ROASTED_MALT), new ItemStack(ModItems.CRUSHED_ROASTED_MALT)),
                VanillaTypes.ITEM_STACK, Component.translatable("jei.pivomod.info.roasted_malt"));
        registration.addIngredientInfo(List.of(
                new ItemStack(ModItems.CORIANDER),
                new ItemStack(ModItems.ORANGE_PEEL),
                new ItemStack(ModItems.JUNIPER_BERRIES)
        ), VanillaTypes.ITEM_STACK, Component.translatable("jei.pivomod.info.spice"));
        registration.addIngredientInfo(new ItemStack(ModItems.BEER_GLASS), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.glass"));
        registration.addIngredientInfo(new ItemStack(ModItems.HEAT_LAMP), VanillaTypes.ITEM_STACK,
                Component.translatable("jei.pivomod.info.heat_lamp"));
        addMachineInfo(registration, ModItems.MALTHOUSE, "malthouse");
        addMachineInfo(registration, ModItems.MILL, "mill");
        addMachineInfo(registration, ModItems.MASH_TUN, "mash_tun");
        addMachineInfo(registration, ModItems.KETTLE, "kettle");
        addMachineInfo(registration, ModItems.FERMENTER, "fermenter");
        addMachineInfo(registration, ModItems.BOTTLING_TABLE, "bottling_table");
    }

    /** Short usage hint for a machine item in JEI, sharing the tooltip text of the item. */
    private static void addMachineInfo(IRecipeRegistration registration, ItemLike item, String id) {
        Component text = Component.empty()
                .append(Component.translatable("tooltip.pivomod.machine." + id + ".1"))
                .append(Component.literal("\n\n"))
                .append(Component.translatable("tooltip.pivomod.machine." + id + ".2"))
                .append(Component.literal("\n"))
                .append(Component.translatable("tooltip.pivomod.machine." + id + ".3"));
        registration.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK, text);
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
        registration.addRecipeCatalyst(catalyst(net.minecraft.world.item.Items.CRAFTING_TABLE), POURING);
    }

    private static ItemStack catalyst(ItemLike item) {
        return new ItemStack(item);
    }
}
