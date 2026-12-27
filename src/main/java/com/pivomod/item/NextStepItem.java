package com.pivomod.item;

import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** An intermediate product that tells the player in its tooltip what to do with it next. */
public class NextStepItem extends Item {
    private final String hintKey;

    public NextStepItem(Properties properties, String hintKey) {
        super(properties);
        this.hintKey = hintKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        var green = stack.get(ModComponents.GREEN_BEER_DATA);
        if (green != null) {
            BeerStyle style = BeerStyles.resolve(green.wort(), green.spoiled(), green.bottomFermentation(), green.orangeJuice());
            tooltip.add(BeerStyles.displayName(style.id(), green.wort().primarySpice())
                    .copy().withStyle(ChatFormatting.GOLD));
        }
        var hopped = stack.get(ModComponents.HOPPED_WORT_DATA);
        if (green == null && hopped != null) {
            BeerStyle style = BeerStyles.resolve(hopped, false);
            tooltip.add(BeerStyles.displayName(style.id(), hopped.primarySpice())
                    .copy().withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable(hintKey).withStyle(ChatFormatting.GRAY));
    }
}
