package com.pivomod.item;

import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.drink.DrinkHandler;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/** Beer glass (0.25 L, 250 ml): drink the whole glass in one go. Filled only with finished beer. */
public class BeerGlassItem extends AbstractBeerContainerItem {
    public static final int DRINK_TICKS = 32;

    public BeerGlassItem(Properties properties) {
        super(properties);
    }

    @Override
    public int capacityMl() {
        return BeerData.GLASS_VOLUME;
    }

    @Override
    public Item emptyContainer() {
        return ModItems.EMPTY_GLASS;
    }

    @Override
    protected String containerTooltipKey() {
        return "tooltip.pivomod.glass";
    }

    @Override
    public BeerData dataOf(ItemStack stack) {
        return stack.getOrDefault(ModComponents.BEER_DATA, BeerData.glass(BeerStyles.PALE_ALE_ID));
    }

    @Override
    protected void addControls(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.pivomod.glass.control").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return DRINK_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player player)) {
            return stack;
        }
        BeerData data = dataOf(stack);
        int amount = data.volumeMl();
        if (amount <= 0) {
            return stack;
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            DrinkHandler.consumePortion(serverPlayer, BeerStyles.get(data.style()), amount, amount, false);
        }
        return finishPortion(stack, player, new ItemStack(emptyContainer()));
    }
}
