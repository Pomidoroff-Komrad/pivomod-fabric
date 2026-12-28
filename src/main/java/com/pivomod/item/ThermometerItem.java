package com.pivomod.item;

import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.machine.fermenter.FermenterBlockEntity;
import com.pivomod.temp.TemperatureSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;
import java.util.Locale;

/** Thermometer: right click a block to read its temperature (machine or ambient), right click air for the air. */
public class ThermometerItem extends Item {
    public ThermometerItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.pivomod.thermometer.1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.pivomod.thermometer.2").withStyle(ChatFormatting.GRAY));
    }

    public static String formatTemp(float celsius) {
        return String.format(Locale.ROOT, "%.1f \u00B0C", celsius);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.isClientSide && player != null) {
            BlockPos pos = context.getClickedPos();
            BlockPos machinePos = MachineBlock.controllerPos(level, pos);
            BlockEntity blockEntity = level.getBlockEntity(machinePos);
            if (blockEntity instanceof MachineBlockEntity machine) {
                float temp = blockEntity instanceof FermenterBlockEntity fermenter ? fermenter.currentTemperature() : machine.getTemperature();
                player.displayClientMessage(Component.translatable("message.pivomod.thermometer.machine",
                        machine.getDisplayName(), formatTemp(temp), formatTemp(machine.getAmbient())).withStyle(ChatFormatting.GRAY), true);
            } else {
                float ambient = TemperatureSystem.ambient(level, pos);
                player.displayClientMessage(Component.translatable("message.pivomod.thermometer.ambient",
                        formatTemp(ambient)).withStyle(ChatFormatting.GRAY), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            float ambient = TemperatureSystem.ambient(level, player.blockPosition());
            player.displayClientMessage(Component.translatable("message.pivomod.thermometer.ambient",
                    formatTemp(ambient)).withStyle(ChatFormatting.GRAY), true);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
