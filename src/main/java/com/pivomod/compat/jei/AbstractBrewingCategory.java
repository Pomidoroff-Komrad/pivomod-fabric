package com.pivomod.compat.jei;

import com.pivomod.beer.BeerStyles;
import com.pivomod.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared drawing helpers for the JEI recipe categories. */
abstract class AbstractBrewingCategory<T> implements IRecipeCategory<T> {
    protected static final int WIDTH = 150;
    protected static final int HEIGHT = 82;

    protected final IGuiHelper guiHelper;
    protected final RecipeType<T> type;
    protected final String titleKey;
    protected final ItemStack iconStack;
    protected final IDrawable icon;

    protected AbstractBrewingCategory(IGuiHelper guiHelper, RecipeType<T> type, String titleKey, ItemStack iconStack) {
        this.guiHelper = guiHelper;
        this.type = type;
        this.titleKey = titleKey;
        this.iconStack = iconStack;
        this.icon = guiHelper.createDrawableItemStack(iconStack);
    }

    @Override
    public RecipeType<T> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(titleKey);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    protected static void text(GuiGraphics graphics, String text, int x, int y) {
        graphics.drawString(Minecraft.getInstance().font, text, x, y, 0x404040, false);
    }

    protected static void addFuel(IRecipeLayoutBuilder builder, int x, int y) {
        builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, x, y)
                .addItemStack(new ItemStack(Items.COAL))
                .addItemStack(new ItemStack(Items.CHARCOAL))
                .addItemStack(new ItemStack(Items.OAK_LOG))
                .setStandardSlotBackground();
    }

    protected static ItemStack stack(net.minecraft.world.item.Item item, int count) {
        return new ItemStack(item, count);
    }

    protected static ItemStack hops(int count) {
        return new ItemStack(ModItems.HOPS, count);
    }

    protected static ItemStack paleAleBottle(int count) {
        return JeiStacks.bottle(BeerStyles.PALE_ALE_ID, count);
    }

    @Override
    public void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        drawLines(recipe, graphics);
    }

    protected void drawLines(T recipe, GuiGraphics graphics) {
    }
}
