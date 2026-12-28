package com.pivomod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Block item of a brewing machine: shows a short "what goes in / what happens" hint in the
 * tooltip, so a new player does not have to open the book or JEI to use the machine.
 */
public class MachineBlockItem extends BlockItem {
    private final String hintPrefix;

    public MachineBlockItem(Block block, Properties properties, String hintPrefix) {
        super(block, properties);
        this.hintPrefix = hintPrefix;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(hintPrefix + ".1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable(hintPrefix + ".2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(hintPrefix + ".3").withStyle(ChatFormatting.DARK_GRAY));
    }
}
