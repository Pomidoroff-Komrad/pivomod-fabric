package com.pivomod.registry;

import com.pivomod.Pivomod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.component.WortData;
import com.pivomod.item.AbstractBeerContainerItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public final class ModCreativeTabs {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    public static final CreativeModeTab BREWING = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Pivomod.id("brewing"), net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.pivomod.brewing"))
            .icon(() -> new ItemStack(ModItems.HOPS))
            .displayItems((parameters, output) -> {
                // Raw materials and containers
                output.accept(ModItems.HOPS);
                output.accept(ModItems.HOP_RHIZOME);
                output.accept(ModItems.BARLEY);
                output.accept(ModItems.BARLEY_SEEDS);
                output.accept(ModItems.ORANGE);
                output.accept(ModItems.ORANGE_JUICE);
                output.accept(ModItems.ORANGE_SAPLING);
                output.accept(ModItems.ORANGE_LOG);
                output.accept(ModItems.ORANGE_LEAVES);
                output.accept(ModItems.MALT);
                output.accept(ModItems.DARK_MALT);
                output.accept(ModItems.ROASTED_MALT);
                output.accept(ModItems.CRUSHED_MALT);
                output.accept(ModItems.CRUSHED_DARK_MALT);
                output.accept(ModItems.CRUSHED_ROASTED_MALT);
                output.accept(ModItems.SPENT_GRAIN);
                output.accept(ModItems.ALE_YEAST);
                output.accept(ModItems.CORIANDER);
                output.accept(ModItems.ORANGE_PEEL);
                output.accept(ModItems.JUNIPER_BERRIES);
                output.accept(ModItems.EMPTY_BOTTLE);
                output.accept(ModItems.EMPTY_GLASS);
                // Tools
                output.accept(ModItems.THERMOMETER);
                output.accept(ModItems.MASH_PADDLE);
                output.accept(ModItems.BREWERS_BOOK);
                output.accept(ModItems.HEAT_LAMP);
                // Machines
                output.accept(ModItems.MALTHOUSE);
                output.accept(ModItems.MILL);
                output.accept(ModItems.MASH_TUN);
                output.accept(ModItems.KETTLE);
                output.accept(ModItems.FERMENTER);
                output.accept(ModItems.BOTTLING_TABLE);
                // Process intermediates (samples with components)
                HoppedWortData sampleWort = new HoppedWortData(
                        Map.of(BeerStyles.GRAIN_PALE_MALT, 1),
                        Map.of(BeerStyles.HOP_HOPS, 1),
                        Map.of(BeerStyles.HOP_HOPS, 1));
                output.accept(withComponent(new ItemStack(ModItems.WORT_BUCKET),
                        ModComponents.WORT_DATA, WortData.of(BeerStyles.GRAIN_PALE_MALT, 1)));
                output.accept(withComponent(new ItemStack(ModItems.COOLED_WORT_BUCKET),
                        ModComponents.HOPPED_WORT_DATA, sampleWort));
                output.accept(withComponent(new ItemStack(ModItems.GREEN_BEER_BUCKET),
                        ModComponents.GREEN_BEER_DATA, new GreenBeerData(sampleWort, false)));
                // Beer samples of every style
                for (BeerStyle style : BeerStyles.all().values()) {
                    output.accept(withComponent(new ItemStack(ModItems.BEER_BOTTLE),
                            ModComponents.BEER_DATA, BeerData.fresh(style.id())));
                    output.accept(withComponent(new ItemStack(ModItems.BEER_GLASS),
                            ModComponents.BEER_DATA, BeerData.glass(style.id())));
                }
                // Spiced pale ale samples: show the colour change of every spice at a glance
                for (BeerSpices.Spice spice : BeerSpices.all().values()) {
                    ItemStack spicedBottle = new ItemStack(ModItems.BEER_BOTTLE);
                    output.accept(AbstractBeerContainerItem.withBeer(spicedBottle,
                            BeerData.fresh(BeerStyles.PALE_ALE_ID), spice.id()));
                    ItemStack spicedGlass = new ItemStack(ModItems.BEER_GLASS);
                    output.accept(AbstractBeerContainerItem.withBeer(spicedGlass,
                            BeerData.glass(BeerStyles.PALE_ALE_ID), spice.id()));
                }
            })
            .build());

    private ModCreativeTabs() {
    }

    private static <T> ItemStack withComponent(ItemStack stack, DataComponentType<T> type, T value) {
        stack.set(type, value);
        return stack;
    }
}
