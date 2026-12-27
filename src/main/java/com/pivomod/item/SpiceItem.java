package com.pivomod.item;

import com.pivomod.beer.BeerSpices;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A brewing spice: one pinch in the kettle changes the colour and name of the beer. */
public class SpiceItem extends Item {
    private final ResourceLocation spiceId;

    public SpiceItem(Properties properties, ResourceLocation spiceId) {
        super(properties);
        this.spiceId = spiceId;
    }

    public ResourceLocation spiceId() {
        return spiceId;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BeerSpices.Spice spice = BeerSpices.get(spiceId);
        if (spice != null) {
            tooltip.add(Component.translatable(spice.flavorKey()).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.pivomod.spice.hint").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
