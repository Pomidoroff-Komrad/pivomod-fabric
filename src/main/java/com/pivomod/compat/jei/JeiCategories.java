package com.pivomod.compat.jei;

import com.pivomod.beer.BeerStyles;
import com.pivomod.compat.jei.JeiRecipes.BoilingRecipe;
import com.pivomod.compat.jei.JeiRecipes.BottlingRecipe;
import com.pivomod.compat.jei.JeiRecipes.FermentingRecipe;
import com.pivomod.compat.jei.JeiRecipes.MaltingRecipe;
import com.pivomod.compat.jei.JeiRecipes.MashingRecipe;
import com.pivomod.machine.malthouse.MaltType;
import com.pivomod.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static com.pivomod.compat.jei.PivomodJeiPlugin.BOILING;
import static com.pivomod.compat.jei.PivomodJeiPlugin.BOTTLING;
import static com.pivomod.compat.jei.PivomodJeiPlugin.FERMENTING;
import static com.pivomod.compat.jei.PivomodJeiPlugin.MALTING;
import static com.pivomod.compat.jei.PivomodJeiPlugin.MASHING;
import static com.pivomod.compat.jei.PivomodJeiPlugin.POURING;

/** The JEI categories: malting, mashing, boiling, fermenting, bottling and pouring. */
final class JeiCategories {
    private JeiCategories() {
    }
}

class MaltingCategory extends AbstractBrewingCategory<MaltingRecipe> {
    MaltingCategory(IGuiHelper guiHelper) {
        super(guiHelper, MALTING, "jei.pivomod.category.malting", new ItemStack(ModItems.MALTHOUSE));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MaltingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(new ItemStack(ModItems.BARLEY, recipe.barleyCount())).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(new ItemStack(Items.WATER_BUCKET)).setStandardSlotBackground();
        addFuel(builder, 34, 32);
        MaltType malt = MaltType.byName(recipe.malt());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(malt.maltStack(recipe.maltCount())).setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(Items.BUCKET)).setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, MaltingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(MaltingRecipe recipe, GuiGraphics graphics) {
        MaltType malt = MaltType.byName(recipe.malt());
        String range = Math.round(malt.minTemp) + "\u2013" + Math.round(malt.maxTemp) + " \u00B0C";
        text(graphics, Component.translatable("jei.pivomod.malting.line1").getString(), 8, 58);
        text(graphics, Component.translatable("jei.pivomod.malting.line2", malt.displayName(), range, malt.durationText()).getString(), 8, 69);
    }
}

class MashingCategory extends AbstractBrewingCategory<MashingRecipe> {
    MashingCategory(IGuiHelper guiHelper) {
        super(guiHelper, MASHING, "jei.pivomod.category.mashing", new ItemStack(ModItems.MASH_TUN));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MashingRecipe recipe, IFocusGroup focuses) {
        MaltType malt = MaltType.byName(recipe.malt());
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(new ItemStack(malt.crushedItem())).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(new ItemStack(Items.WATER_BUCKET)).setStandardSlotBackground();
        addFuel(builder, 34, 32);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.wortBucket(malt.grainId())).setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(ModItems.SPENT_GRAIN, 2)).setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, MashingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(MashingRecipe recipe, GuiGraphics graphics) {
        text(graphics, Component.translatable("jei.pivomod.mashing.line1").getString(), 8, 58);
        text(graphics, Component.translatable("jei.pivomod.mashing.line2").getString(), 8, 69);
    }
}

class BoilingCategory extends AbstractBrewingCategory<BoilingRecipe> {
    BoilingCategory(IGuiHelper guiHelper) {
        super(guiHelper, BOILING, "jei.pivomod.category.boiling", new ItemStack(ModItems.KETTLE));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BoilingRecipe recipe, IFocusGroup focuses) {
        net.minecraft.resources.ResourceLocation grainId = "roasted".equals(recipe.grain())
                ? BeerStyles.GRAIN_ROASTED_MALT : BeerStyles.GRAIN_PALE_MALT;
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(JeiStacks.wortBucket(grainId)).setStandardSlotBackground();
        if (recipe.hops() > 0) {
            builder.addSlot(RecipeIngredientRole.INPUT, 34, 8).addItemStack(hops(recipe.hops())).setStandardSlotBackground();
        }
        ItemStack spice = spice(recipe.spice());
        if (!spice.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(spice).setStandardSlotBackground();
        }
        addFuel(builder, 34, 32);
        net.minecraft.resources.ResourceLocation spiceId = recipe.spice() == null
                ? null : com.pivomod.Pivomod.id(recipe.spice());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.cooledWortBucket(grainId, recipe.hops(), spiceId)).setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(Items.BUCKET)).setOutputSlotBackground();
    }

    private static ItemStack spice(String id) {
        if (id == null) {
            return ItemStack.EMPTY;
        }
        return switch (id) {
            case "coriander" -> new ItemStack(ModItems.CORIANDER);
            case "orange_peel" -> new ItemStack(ModItems.ORANGE_PEEL);
            case "juniper_berries" -> new ItemStack(ModItems.JUNIPER_BERRIES);
            default -> ItemStack.EMPTY;
        };
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, BoilingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(BoilingRecipe recipe, GuiGraphics graphics) {
        text(graphics, Component.translatable("jei.pivomod.boiling.line1").getString(), 8, 58);
        text(graphics, Component.translatable("jei.pivomod.boiling.line2").getString(), 8, 69);
    }
}

class FermentingCategory extends AbstractBrewingCategory<FermentingRecipe> {
    FermentingCategory(IGuiHelper guiHelper) {
        super(guiHelper, FERMENTING, "jei.pivomod.category.fermenting", new ItemStack(ModItems.FERMENTER));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FermentingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, recipe.bottom() ? 8 : 32)
                .addItemStack(JeiStacks.cooledWortBucket(BeerStyles.GRAIN_PALE_MALT, recipe.hops(), null))
                .setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, recipe.bottom() ? 32 : 8).addItemStack(new ItemStack(ModItems.ALE_YEAST)).setStandardSlotBackground();
        if (recipe.juice()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 34, 20).addItemStack(new ItemStack(ModItems.ORANGE_JUICE)).setStandardSlotBackground();
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8)
                .addItemStack(JeiStacks.greenBeerBucket(recipe.bottom(), recipe.juice(), recipe.hops(), null))
                .setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(ModItems.ALE_YEAST)).setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, FermentingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(FermentingRecipe recipe, GuiGraphics graphics) {
        String mode = recipe.bottom() ? "bottom" : "top";
        text(graphics, Component.translatable("jei.pivomod.ferment." + mode).getString(), 8, 58);
        String second = recipe.juice() ? "jei.pivomod.ferment.juice"
                : (recipe.hops() >= 3 ? "jei.pivomod.ferment.ipa" : "jei.pivomod.ferment.start");
        text(graphics, Component.translatable(second).getString(), 8, 69);
    }
}

class BottlingCategory extends AbstractBrewingCategory<BottlingRecipe> {
    BottlingCategory(IGuiHelper guiHelper) {
        super(guiHelper, BOTTLING, "jei.pivomod.category.bottling", new ItemStack(ModItems.BOTTLING_TABLE));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BottlingRecipe recipe, IFocusGroup focuses) {
        var style = recipe.juice() ? BeerStyles.ORANGE_BEER_ID
                : (recipe.bottom() ? BeerStyles.PALE_LAGER_ID : BeerStyles.PALE_ALE_ID);
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 8)
                .addItemStack(JeiStacks.greenBeerBucket(recipe.bottom(), recipe.juice(), 2, null))
                .setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(new ItemStack(Items.SUGAR)).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 34, 32).addItemStack(new ItemStack(ModItems.EMPTY_BOTTLE, 2)).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.bottle(style, 2)).setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(Items.BUCKET)).setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, BottlingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(BottlingRecipe recipe, GuiGraphics graphics) {
        text(graphics, Component.translatable("jei.pivomod.bottling.line1").getString(), 8, 58);
        text(graphics, Component.translatable("jei.pivomod.bottling.line2").getString(), 8, 69);
    }
}

class PouringCategory extends AbstractBrewingCategory<BottlingRecipe> {
    PouringCategory(IGuiHelper guiHelper) {
        super(guiHelper, POURING, "jei.pivomod.category.pouring", new ItemStack(ModItems.BEER_GLASS));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BottlingRecipe recipe, IFocusGroup focuses) {
        var style = recipe.bottom() ? BeerStyles.PALE_LAGER_ID : BeerStyles.PALE_ALE_ID;
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(JeiStacks.bottle(style, 1)).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(new ItemStack(ModItems.EMPTY_GLASS, 2)).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.glass(style, 2)).setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(ModItems.EMPTY_BOTTLE)).setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, BottlingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(BottlingRecipe recipe, GuiGraphics graphics) {
        text(graphics, Component.translatable("jei.pivomod.pouring.line1").getString(), 8, 58);
        text(graphics, Component.translatable("jei.pivomod.pouring.line2").getString(), 8, 69);
    }
}
