package com.pivomod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Block item of the heat lamp with a short explanation of its crop bonus. */
public class HeatLampItem extends BlockItem {
    public HeatLampItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.pivomod.heat_lamp.1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.pivomod.heat_lamp.2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.pivomod.heat_lamp.3").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.pivomod.heat_lamp.4").withStyle(ChatFormatting.DARK_GRAY));
    }
}
