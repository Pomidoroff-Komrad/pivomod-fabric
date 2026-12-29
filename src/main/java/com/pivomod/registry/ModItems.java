package com.pivomod.registry;

import com.pivomod.Pivomod;
import com.pivomod.beer.BeerSpices;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.item.BeerBottleItem;
import com.pivomod.item.BeerGlassItem;
import com.pivomod.item.BrewersBookItem;
import com.pivomod.item.HeatLampItem;
import com.pivomod.item.MachineBlockItem;
import com.pivomod.item.NextStepItem;
import com.pivomod.item.OrangeJuiceItem;
import com.pivomod.item.SpiceItem;
import com.pivomod.item.ThermometerItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;

public final class ModItems {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    // Block items of the machines (with a short usage hint in the tooltip)
    public static final BlockItem MALTHOUSE = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("malthouse"),
            new MachineBlockItem(ModBlocks.MALTHOUSE, new Item.Properties(), "tooltip.pivomod.machine.malthouse"));
    public static final BlockItem MILL = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("mill"),
            new MachineBlockItem(ModBlocks.MILL, new Item.Properties(), "tooltip.pivomod.machine.mill"));
    public static final BlockItem MASH_TUN = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("mash_tun"),
            new MachineBlockItem(ModBlocks.MASH_TUN, new Item.Properties(), "tooltip.pivomod.machine.mash_tun"));
    public static final BlockItem KETTLE = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("kettle"),
            new MachineBlockItem(ModBlocks.KETTLE, new Item.Properties(), "tooltip.pivomod.machine.kettle"));
    public static final BlockItem FERMENTER = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("fermenter"),
            new MachineBlockItem(ModBlocks.FERMENTER, new Item.Properties(), "tooltip.pivomod.machine.fermenter"));
    public static final BlockItem BOTTLING_TABLE = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("bottling_table"),
            new MachineBlockItem(ModBlocks.BOTTLING_TABLE, new Item.Properties(), "tooltip.pivomod.machine.bottling_table"));
    public static final BlockItem ORANGE_LOG = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("orange_log"), new BlockItem(ModBlocks.ORANGE_LOG, new Item.Properties()));
    public static final BlockItem ORANGE_LEAVES = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("orange_leaves"), new BlockItem(ModBlocks.ORANGE_LEAVES, new Item.Properties()));
    public static final BlockItem ORANGE_SAPLING = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("orange_sapling"), new BlockItem(ModBlocks.ORANGE_SAPLING, new Item.Properties()));
    public static final HeatLampItem HEAT_LAMP = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("heat_lamp"),
            new HeatLampItem(ModBlocks.HEAT_LAMP, new Item.Properties()));

    // Raw materials and seeds
    public static final Item HOPS = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("hops"), new Item(new Item.Properties()));
    public static final ItemNameBlockItem HOP_RHIZOME = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("hop_rhizome"),
            new ItemNameBlockItem(ModBlocks.HOP_CROP, new Item.Properties()));
    public static final ItemNameBlockItem HOP_SEEDS = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("hop_seeds"),
            new ItemNameBlockItem(ModBlocks.HOP_CROP, new Item.Properties()));
    public static final Item BARLEY = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("barley"), new Item(new Item.Properties()));
    public static final ItemNameBlockItem BARLEY_SEEDS = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("barley_seeds"),
            new ItemNameBlockItem(ModBlocks.BARLEY_CROP, new Item.Properties()));
    // Intermediates carry a "what to do next" tooltip line
    public static final Item MALT = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("malt"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.malt"));
    public static final Item DARK_MALT = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("dark_malt"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.dark_malt"));
    public static final Item ROASTED_MALT = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("roasted_malt"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.roasted_malt"));
    public static final Item CRUSHED_MALT = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("crushed_malt"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.crushed_malt"));
    public static final Item CRUSHED_DARK_MALT = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("crushed_dark_malt"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.crushed_dark_malt"));
    public static final Item CRUSHED_ROASTED_MALT = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("crushed_roasted_malt"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.crushed_roasted_malt"));
    public static final Item SPENT_GRAIN = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("spent_grain"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.spent_grain"));
    public static final Item ALE_YEAST = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("ale_yeast"),
            new NextStepItem(new Item.Properties(), "tooltip.pivomod.next.ale_yeast"));

    // Orange fruit from orange trees; pressed into orange juice and peel for the kettle and fermenter
    public static final Item ORANGE = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("orange"),
            new NextStepItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()),
                    "tooltip.pivomod.next.orange"));

    // Brewing spices: one pinch in the kettle changes the colour and name of the beer
    public static final Item CORIANDER = Registry.register(BuiltInRegistries.ITEM, BeerSpices.CORIANDER_ID,
            new SpiceItem(new Item.Properties(), BeerSpices.CORIANDER_ID));
    public static final Item ORANGE_PEEL = Registry.register(BuiltInRegistries.ITEM, BeerSpices.ORANGE_PEEL_ID,
            new SpiceItem(new Item.Properties(), BeerSpices.ORANGE_PEEL_ID));
    public static final Item JUNIPER_BERRIES = Registry.register(BuiltInRegistries.ITEM, BeerSpices.JUNIPER_BERRIES_ID,
            new SpiceItem(new Item.Properties(), BeerSpices.JUNIPER_BERRIES_ID));

    // Containers
    public static final Item EMPTY_BOTTLE = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("empty_bottle"), new Item(new Item.Properties()));
    public static final Item EMPTY_GLASS = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("empty_glass"), new Item(new Item.Properties()));
    public static final OrangeJuiceItem ORANGE_JUICE = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("orange_juice"),
            new OrangeJuiceItem(new Item.Properties().stacksTo(16)
                    .craftRemainder(ModItems.EMPTY_BOTTLE)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build())));

    // Process intermediates (components are set by the machines)
    public static final Item WORT_BUCKET = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("wort_bucket"),
            new NextStepItem(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET), "tooltip.pivomod.next.wort_bucket"));
    public static final Item COOLED_WORT_BUCKET = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("cooled_wort_bucket"),
            new NextStepItem(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET), "tooltip.pivomod.next.cooled_wort_bucket"));
    public static final Item GREEN_BEER_BUCKET = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("green_beer_bucket"),
            new NextStepItem(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET), "tooltip.pivomod.next.green_beer_bucket"));

    // Beer and tools
    public static final BeerBottleItem BEER_BOTTLE = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("beer_bottle"),
            new BeerBottleItem(new Item.Properties().stacksTo(16)));
    public static final BeerGlassItem BEER_GLASS = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("beer_glass"),
            new BeerGlassItem(new Item.Properties().stacksTo(16)));
    public static final ThermometerItem THERMOMETER = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("thermometer"),
            new ThermometerItem(new Item.Properties().stacksTo(1)));
    public static final BrewersBookItem BREWERS_BOOK = Registry.register(BuiltInRegistries.ITEM, Pivomod.id("brewers_book"),
            new BrewersBookItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }
}
