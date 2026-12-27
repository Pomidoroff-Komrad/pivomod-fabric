package com.pivomod.compat.jei;

import com.pivomod.beer.BeerStyles;
import com.pivomod.compat.jei.JeiRecipes.BoilingRecipe;
import com.pivomod.compat.jei.JeiRecipes.BottlingRecipe;
import com.pivomod.compat.jei.JeiRecipes.FermentingRecipe;
import com.pivomod.compat.jei.JeiRecipes.MaltingRecipe;
import com.pivomod.compat.jei.JeiRecipes.MashingRecipe;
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

/** The five JEI categories: malting, mashing, boiling, fermenting, bottling/pouring. */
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
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(new ItemStack(ModItems.MALT, recipe.maltCount())).setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(Items.BUCKET)).setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, MaltingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(MaltingRecipe recipe, GuiGraphics graphics) {
        text(graphics, "2:30 steep \u2192 6:40 germinate", 8, 58);
        text(graphics, "2:00 kiln at 55\u201385 \u00B0C, coal or logs", 8, 69);
    }
}

class MashingCategory extends AbstractBrewingCategory<MashingRecipe> {
    MashingCategory(IGuiHelper guiHelper) {
        super(guiHelper, MASHING, "jei.pivomod.category.mashing", new ItemStack(ModItems.MASH_TUN));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MashingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(new ItemStack(ModItems.CRUSHED_MALT)).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(new ItemStack(Items.WATER_BUCKET)).setStandardSlotBackground();
        addFuel(builder, 34, 32);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.wortBucket()).setOutputSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(ModItems.SPENT_GRAIN, 2)).setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, MashingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(MashingRecipe recipe, GuiGraphics graphics) {
        text(graphics, "60 \u00B0C: stir with the mash paddle", 8, 58);
        text(graphics, "62\u201367 \u00B0C for 5:00, then lauter 1:00", 8, 69);
    }
}

class BoilingCategory extends AbstractBrewingCategory<BoilingRecipe> {
    BoilingCategory(IGuiHelper guiHelper) {
        super(guiHelper, BOILING, "jei.pivomod.category.boiling", new ItemStack(ModItems.KETTLE));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BoilingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(JeiStacks.wortBucket()).setStandardSlotBackground();
        if (recipe.hops()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 34, 8).addItemStack(hops(2)).setStandardSlotBackground();
        }
        ItemStack spice = spice(recipe.spice());
        if (!spice.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(spice).setStandardSlotBackground();
        }
        addFuel(builder, 34, 32);
        net.minecraft.resources.ResourceLocation spiceId = recipe.spice() == null
                ? null : com.pivomod.Pivomod.id(recipe.spice());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.cooledWortBucket(spiceId)).setOutputSlotBackground();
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
        builder.addSlot(RecipeIngredientRole.INPUT, 10, recipe.bottom() ? 8 : 32).addItemStack(JeiStacks.cooledWortBucket()).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, recipe.bottom() ? 32 : 8).addItemStack(new ItemStack(ModItems.ALE_YEAST)).setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.greenBeerBucket(recipe.bottom())).setOutputSlotBackground();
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
        text(graphics, Component.translatable("jei.pivomod.ferment.start").getString(), 8, 69);
    }
}

class BottlingCategory extends AbstractBrewingCategory<BottlingRecipe> {
    BottlingCategory(IGuiHelper guiHelper) {
        super(guiHelper, BOTTLING, "jei.pivomod.category.bottling", new ItemStack(ModItems.BOTTLING_TABLE));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BottlingRecipe recipe, IFocusGroup focuses) {
        var style = recipe.bottom() ? BeerStyles.PALE_LAGER_ID : BeerStyles.PALE_ALE_ID;
        if (!recipe.pouring()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(JeiStacks.greenBeerBucket(recipe.bottom())).setStandardSlotBackground();
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(new ItemStack(Items.SUGAR)).setStandardSlotBackground();
            builder.addSlot(RecipeIngredientRole.INPUT, 34, 32).addItemStack(new ItemStack(ModItems.EMPTY_BOTTLE, 2)).setStandardSlotBackground();
            builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.bottle(style, 2)).setOutputSlotBackground();
            builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(Items.BUCKET)).setOutputSlotBackground();
        } else {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 8).addItemStack(JeiStacks.bottle(style, 1)).setStandardSlotBackground();
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 32).addItemStack(new ItemStack(ModItems.EMPTY_GLASS, 2)).setStandardSlotBackground();
            builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 8).addItemStack(JeiStacks.glass(style, 2)).setOutputSlotBackground();
            builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 32).addItemStack(new ItemStack(ModItems.EMPTY_BOTTLE)).setOutputSlotBackground();
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, BottlingRecipe recipe, IFocusGroup focuses) {
        extras.addRecipeArrow().setPosition(66, 14);
    }

    @Override
    protected void drawLines(BottlingRecipe recipe, GuiGraphics graphics) {
        if (!recipe.pouring()) {
            text(graphics, "1 bucket (1000 ml) = 2 bottles of 500 ml", 8, 58);
            text(graphics, "Condition in the inventory for 1.5 in-game days", 8, 69);
        } else {
            text(graphics, "Pouring: 1 bottle of 500 ml = 2 glasses of 250 ml", 8, 58);
            text(graphics, "Can also be done in hand (bottle + empty glass)", 8, 69);
        }
    }
}
