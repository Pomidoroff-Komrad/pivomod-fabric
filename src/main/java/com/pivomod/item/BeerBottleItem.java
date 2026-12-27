package com.pivomod.item;

import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.drink.DrinkHandler;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Beer bottle (0.5 L, 500 ml). Right click: sip 125 ml / pour into an empty glass held in
 * the other hand. Shift + right click: chug the rest (stronger). Conditions in the inventory
 * turn it from young beer into the finished style. See README.md.
 */
public class BeerBottleItem extends AbstractBeerContainerItem {
    public static final int SIP_TICKS = 16;
    public static final int CHUG_TICKS = 40;

    public BeerBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    public int capacityMl() {
        return BeerData.BOTTLE_VOLUME;
    }

    @Override
    public Item emptyContainer() {
        return ModItems.EMPTY_BOTTLE;
    }

    @Override
    protected String containerTooltipKey() {
        return "tooltip.pivomod.bottle";
    }

    @Override
    protected void addControls(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.pivomod.bottle.control.sip").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.pivomod.bottle.control.chug").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.pivomod.bottle.control.pour").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BeerData data = dataOf(stack);
        if (!data.isReady(level.getGameTime())) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.pivomod.not_ready"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack other = player.getItemInHand(otherHand);
        if (other.is(ModItems.EMPTY_GLASS)) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                pourInHand(serverPlayer, hand, otherHand, stack, data, other);
            }
            return InteractionResultHolder.success(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return entity.isShiftKeyDown() ? CHUG_TICKS : SIP_TICKS;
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
        if (!data.isReady(level.getGameTime())) {
            return stack;
        }
        boolean chug = player.isShiftKeyDown();
        int amount = chug ? data.volumeMl() : Math.min(BeerData.SIP_VOLUME, data.volumeMl());
        if (amount <= 0) {
            return stack;
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            DrinkHandler.consumePortion(serverPlayer, BeerStyles.get(data.style()), data.volumeMl(), amount, chug);
        }
        int remaining = data.volumeMl() - amount;
        ItemStack used = remaining <= 0 ? new ItemStack(emptyContainer()) : stack.copyWithCount(1);
        if (remaining > 0) {
            used.set(ModComponents.BEER_DATA, data.withVolume(remaining));
        }
        return finishPortion(stack, player, used);
    }

    /** Conditions young beer into the finished drink once readyAt has passed. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level instanceof ServerLevel serverLevel) {
            BeerData data = stack.get(ModComponents.BEER_DATA);
            if (data != null && data.readyAt() > 0L && serverLevel.getGameTime() >= data.readyAt()) {
                stack.set(ModComponents.BEER_DATA, data.ready());
            }
        }
    }

    /**
     * Core of pouring one glass (250 ml) out of a bottle. Returns {@code null} when the bottle
     * holds less than a full glass. Portions of 250 ml and more yield a glass plus either a
     * half-empty bottle or an empty bottle.
     */
    public static PourResult pourOneGlass(ItemStack bottle, BeerData data) {
        if (data.volumeMl() < BeerData.GLASS_VOLUME) {
            return null;
        }
        ItemStack filledGlass = new ItemStack(ModItems.BEER_GLASS);
        withBeer(filledGlass, BeerData.glass(data.style()), spiceOf(bottle));

        int remaining = data.volumeMl() - BeerData.GLASS_VOLUME;
        ItemStack bottleAfter;
        if (remaining <= 0) {
            bottleAfter = new ItemStack(ModItems.EMPTY_BOTTLE);
        } else {
            bottleAfter = bottle.copyWithCount(1);
            bottleAfter.set(ModComponents.BEER_DATA, data.withVolume(remaining));
        }
        return new PourResult(bottleAfter, filledGlass);
    }

    /** Result of an in-hand pour: what is left in the bottle hand and what goes into the glass hand. */
    public record PourResult(ItemStack bottleAfter, ItemStack glassFilled) {
    }

    /** Pours 250 ml from the bottle into the empty glass held in the other hand. */
    private static void pourInHand(ServerPlayer player, InteractionHand hand, InteractionHand otherHand,
                                   ItemStack bottle, BeerData data, ItemStack glassStack) {
        PourResult result = pourOneGlass(bottle, data);
        if (result == null) {
            player.displayClientMessage(Component.translatable("message.pivomod.pour_too_little", data.volumeMl()), true);
            return;
        }

        glassStack.shrink(1);
        if (glassStack.isEmpty()) {
            player.setItemInHand(otherHand, result.glassFilled());
        } else if (!player.getInventory().add(result.glassFilled())) {
            player.drop(result.glassFilled(), false);
        }
        // One bottle of the stack was poured. With more bottles in hand only that bottle changes;
        // the rest of the stack stays full and the half-empty or empty bottle goes to the inventory.
        if (bottle.getCount() > 1) {
            bottle.shrink(1);
            if (!player.getInventory().add(result.bottleAfter())) {
                player.drop(result.bottleAfter(), false);
            }
        } else {
            player.setItemInHand(hand, result.bottleAfter());
        }
        player.playNotifySound(SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8F, 1.4F);
        player.inventoryMenu.broadcastChanges();
        player.containerMenu.broadcastChanges();
    }
}
