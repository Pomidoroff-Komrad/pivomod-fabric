package com.pivomod.item;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.drink.DrinkMath;
import com.pivomod.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Common base of the beer bottle and the beer glass: dynamic name by style, tooltips,
 * and access to the BeerData component. See README.md.
 */
public abstract class AbstractBeerContainerItem extends Item {
    protected AbstractBeerContainerItem(Properties properties) {
        super(properties);
    }

    /** Full volume of the container in millilitres. */
    public abstract int capacityMl();

    /** Item left after the beer has been drunk. */
    public abstract Item emptyContainer();

    /** Translation key of the container line in the tooltip. */
    protected abstract String containerTooltipKey();

    /** BeerData of the stack, or a ready sample of the house pale ale if absent. */
    public BeerData dataOf(ItemStack stack) {
        return stack.getOrDefault(ModComponents.BEER_DATA, new BeerData(BeerStyles.PALE_ALE_ID, 0L, capacityMl()));
    }

    /** Optional spice component of the stack, or {@code null} for unspiced beer. */
    @Nullable
    public static ResourceLocation spiceOf(ItemStack stack) {
        return stack.get(ModComponents.BEER_SPICE);
    }

    /** Writes BeerData and the optional spice component onto a bottle or glass stack. */
    public static ItemStack withBeer(ItemStack stack, BeerData data, @Nullable ResourceLocation spice) {
        stack.set(ModComponents.BEER_DATA, data);
        if (spice != null) {
            stack.set(ModComponents.BEER_SPICE, spice);
        }
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        BeerData data = dataOf(stack);
        if (data.isYoung()) {
            return Component.translatable("item.pivomod.young_beer");
        }
        return BeerStyles.displayName(data.style(), spiceOf(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BeerData data = dataOf(stack);
        ResourceLocation spiceId = spiceOf(stack);
        BeerStyle style = BeerStyles.get(data.style());
        tooltip.add(Component.translatable(containerTooltipKey()).withStyle(ChatFormatting.GRAY));
        if (data.isYoung()) {
            tooltip.add(Component.translatable("tooltip.pivomod.young_conditioning").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.pivomod.young_hint").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(statsLine(style, spiceId));
        if (!style.bonusEffects().isEmpty()) {
            tooltip.add(effectsLine(style, data.volumeMl()).copy().withStyle(
                    style.id().equals(BeerStyles.SPOILED_ID) ? ChatFormatting.RED : ChatFormatting.GREEN));
        }
        BeerSpices.Spice spice = BeerSpices.get(spiceId);
        if (spice != null && !style.id().equals(BeerStyles.SPOILED_ID)) {
            tooltip.add(Component.translatable("tooltip.pivomod.spice_used", spice.displayName()).withStyle(ChatFormatting.GOLD));
        }
        if (data.volumeMl() < capacityMl()) {
            tooltip.add(Component.translatable("tooltip.pivomod.remaining", data.volumeMl()).withStyle(ChatFormatting.YELLOW));
        }
        if (style.id().equals(BeerStyles.SPOILED_ID)) {
            tooltip.add(Component.translatable("tooltip.pivomod.spoiled_warning").withStyle(ChatFormatting.RED));
        }
        addControls(tooltip);
    }

    /**
     * Plain-text stats line shared by tooltips and the book, e.g.
     * "4.5% ABV, 32 IBU, 6 SRM" (localized). The book draws the beer colour swatch itself.
     */
    public static Component statsLine(BeerStyle style) {
        return statsLine(style, null);
    }

    /** Stats line with the SRM value shifted by an optional spice. */
    public static Component statsLine(BeerStyle style, @Nullable ResourceLocation spiceId) {
        return Component.translatable("tooltip.pivomod.stats",
                String.format(Locale.ROOT, "%.1f", style.abv()), style.ibu(), BeerStyles.srm(style, spiceId))
                .withStyle(ChatFormatting.GRAY);
    }

    /**
     * Bonus effects of a style with the durations actually granted by {@code volumeMl} millilitres
     * (without chugging), e.g. "Speed 30 s, Haste 25 s". Empty component when there are none.
     */
    public static Component effectsLine(BeerStyle style, int volumeMl) {
        if (style.bonusEffects().isEmpty()) {
            return Component.empty();
        }
        MutableComponent list = Component.empty();
        boolean first = true;
        for (BeerStyle.BonusEffect bonus : style.bonusEffects()) {
            if (!first) {
                list.append(Component.literal(", "));
            }
            first = false;
            int ticks = DrinkMath.scaledDuration(bonus.durationTicks(), volumeMl, false);
            list.append(Component.translatable("tooltip.pivomod.effect_entry",
                    bonus.effect().value().getDisplayName(), secondsText(ticks)));
        }
        return Component.translatable("tooltip.pivomod.effects", list);
    }

    /** Whole seconds as "20", fractional ones as "12.5" (locale-independent decimal point). */
    public static String secondsText(int ticks) {
        if (ticks % 20 == 0) {
            return Integer.toString(ticks / 20);
        }
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0);
    }

    /**
     * Finishes a drink from a stack of containers. With a single container the returned stack
     * replaces the hand item (an empty container or a smaller portion). With several containers in
     * one stack only the one being drunk changes: the rest stay full and the result is added to the
     * inventory, or dropped when it is full.
     */
    protected ItemStack finishPortion(ItemStack stack, Player player, ItemStack resultForUsed) {
        if (stack.getCount() <= 1) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.inventoryMenu.broadcastChanges();
            }
            return resultForUsed;
        }
        stack.shrink(1);
        if (!player.getInventory().add(resultForUsed)) {
            player.drop(resultForUsed, false);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
        return stack;
    }

    protected abstract void addControls(List<Component> tooltip);
}
