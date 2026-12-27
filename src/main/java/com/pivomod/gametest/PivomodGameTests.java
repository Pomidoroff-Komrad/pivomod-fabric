package com.pivomod.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import com.pivomod.Pivomod;
import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyles;
import com.pivomod.component.BeerData;
import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.component.WortData;
import com.pivomod.drink.DrinkMath;
import com.pivomod.item.BeerBottleItem;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.machine.MachineFuels;
import com.pivomod.machine.bottling.BottlingTableBlockEntity;
import com.pivomod.machine.fermenter.Fermentation;
import com.pivomod.machine.fermenter.FermenterBlockEntity;
import com.pivomod.machine.kettle.KettleBlockEntity;
import com.pivomod.machine.malthouse.MalthouseBlockEntity;
import com.pivomod.machine.mash.MashTunBlockEntity;
import com.pivomod.machine.mill.MillBlockEntity;
import com.pivomod.recipe.OrangeJuiceRecipe;
import com.pivomod.recipe.PouringRecipe;
import com.pivomod.registry.ModBlocks;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import com.pivomod.temp.TemperatureSystem;
import com.pivomod.tutorial.TutorialEvents;
import com.pivomod.tutorial.TutorialState;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;

/** Server-side GameTests of the brewing process. Run with `gradlew runGameTestServer`. */
public class PivomodGameTests implements net.fabricmc.fabric.api.gametest.v1.FabricGameTest {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    // ------------------------------------------------------------------ helpers

    private static <T extends MachineBlockEntity> T place(GameTestHelper helper, Block block, Class<T> type) {
        helper.setBlock(POS, block);
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(POS));
        if (blockEntity == null) {
            throw new IllegalStateException("No block entity for " + block);
        }
        return type.cast(blockEntity);
    }

    private static void tick(MachineBlockEntity be, GameTestHelper helper, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);
        for (int i = 0; i < times; i++) {
            be.serverTick(level, pos, be.getBlockState());
        }
    }

    private static ItemStack sampleCooledWort() {
        ItemStack stack = new ItemStack(ModItems.COOLED_WORT_BUCKET);
        stack.set(ModComponents.HOPPED_WORT_DATA, sampleWort());
        return stack;
    }

    private static HoppedWortData sampleWort() {
        return new HoppedWortData(
                Map.of(BeerStyles.GRAIN_PALE_MALT, 1),
                Map.of(BeerStyles.HOP_HOPS, 1),
                Map.of(BeerStyles.HOP_HOPS, 1));
    }

    // ------------------------------------------------------------------ temperature

    @GameTest(template = "pivomod:empty5")
    public void temperatureBasics(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);
        float biome = TemperatureSystem.biomeTemperature(level, pos);
        helper.assertTrue(biome >= -15.0F && biome <= 35.0F, "biome temperature out of range: " + biome);
        helper.assertTrue(TemperatureSystem.heatPoints(Blocks.FIRE.defaultBlockState()) == 6.0F, "fire heat points");
        helper.assertTrue(TemperatureSystem.coldPoints(Blocks.ICE.defaultBlockState()) == 3.0F, "ice cold points");
        helper.assertTrue(TemperatureSystem.coldPoints(Blocks.BLUE_ICE.defaultBlockState()) == 8.0F, "blue ice cold points");

        float before = TemperatureSystem.ambient(level, pos);
        helper.setBlock(POS.east(), Blocks.MAGMA_BLOCK);
        BlockState placed = level.getBlockState(helper.absolutePos(POS.east()));
        helper.assertTrue(placed.is(Blocks.MAGMA_BLOCK), "magma block must be placed in the world, got " + placed);
        helper.assertTrue(TemperatureSystem.heatPoints(placed) == 4.0F, "heat points of the placed block");
        helper.assertTrue(TemperatureSystem.localOffset(level, pos) > 0.0F, "local offset must be positive near a heat source");
        float afterHeat = TemperatureSystem.ambient(level, pos);
        helper.assertTrue(afterHeat > before, "a heat source must raise ambient temperature: " + before + " -> " + afterHeat);

        // A lit machine's own fire is modelled by heatDelta: its own block must not count in the
        // ambient around it (otherwise a mash tun would settle above 72 C and stall), while the
        // ambient read at that spot (thermometer, HUD) still feels the machine.
        float ownBefore = TemperatureSystem.machineAmbient(level, pos);
        helper.setBlock(POS, ModBlocks.KETTLE.defaultBlockState().setValue(MachineBlock.LIT, true));
        float ownAfter = TemperatureSystem.machineAmbient(level, pos);
        float feltHere = TemperatureSystem.ambient(level, pos);
        helper.assertTrue(Math.abs(ownAfter - ownBefore) < 0.01F,
                "machineAmbient must skip the machine's own block: " + ownBefore + " -> " + ownAfter);
        helper.assertTrue(feltHere > ownAfter + 2.0F,
                "ambient at the machine's position must still include its heat: " + feltHere + " vs " + ownAfter);
        helper.succeed();
    }

    // ------------------------------------------------------------------ fuel

    @GameTest(template = "pivomod:empty5")
    public void fuelRules(GameTestHelper helper) {
        helper.assertTrue(MachineFuels.burnTicks(new ItemStack(Items.COAL)) == 1600, "coal burns 1600 ticks");
        helper.assertTrue(MachineFuels.burnTicks(new ItemStack(Items.CHARCOAL)) == 1600, "charcoal burns 1600 ticks");
        helper.assertTrue(MachineFuels.burnTicks(new ItemStack(Items.OAK_LOG)) == 600, "logs burn 600 ticks");
        helper.assertTrue(MachineFuels.burnTicks(new ItemStack(Items.BIRCH_PLANKS)) == 0, "planks are not fuel");
        helper.assertTrue(MachineFuels.burnTicks(new ItemStack(Items.LAVA_BUCKET)) == 0, "lava is not fuel");
        helper.assertTrue(MachineFuels.isValidFuel(new ItemStack(Items.OAK_LOG)), "logs are valid fuel");
        helper.assertTrue(!MachineFuels.isValidFuel(new ItemStack(Items.COAL_BLOCK)), "coal block is not fuel");
        helper.succeed();
    }

    // ------------------------------------------------------------------ malthouse

    @GameTest(template = "pivomod:empty5")
    public void malthouseCycle(GameTestHelper helper) {
        MalthouseBlockEntity be = place(helper, ModBlocks.MALTHOUSE, MalthouseBlockEntity.class);
        be.lockAmbientForTest(15.0F);
        be.setItem(MalthouseBlockEntity.SLOT_BARLEY, new ItemStack(ModItems.BARLEY, 2));
        be.setItem(MalthouseBlockEntity.SLOT_WATER, new ItemStack(Items.WATER_BUCKET));
        be.setItem(MalthouseBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 2));

        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == MalthouseBlockEntity.STAGE_STEEPING, "malthouse should start steeping, stage=" + be.getStage());
        helper.assertTrue(be.getBatchSize() == 2, "batch size should be 2");
        helper.assertTrue(be.getItem(MalthouseBlockEntity.SLOT_BARLEY).isEmpty(), "barley must be consumed");
        helper.assertTrue(be.getItem(MalthouseBlockEntity.SLOT_WATER).isEmpty(), "water bucket must be consumed");
        helper.assertTrue(be.getItem(MalthouseBlockEntity.SLOT_BUCKET_OUT).is(Items.BUCKET), "empty bucket must be returned");

        // Jump to the kiln stage (steeping and germination are plain timers).
        be.setStageForTest(MalthouseBlockEntity.STAGE_KILNING, MalthouseBlockEntity.TIME_KILN - 3, 2);
        be.setTemperature(70.0F);
        tick(be, helper, 8);

        helper.assertTrue(be.getStage() == MalthouseBlockEntity.STAGE_IDLE, "malthouse should finish and go idle, stage=" + be.getStage());
        ItemStack malt = be.getItem(MalthouseBlockEntity.SLOT_MALT);
        helper.assertTrue(malt.is(ModItems.MALT) && malt.getCount() == 2, "expected 2 malt, got " + malt);
        helper.assertTrue(be.getBurnTime() > 0, "coal should have been burning during kilning");
        helper.succeed();
    }

    // ------------------------------------------------------------------ mill

    @GameTest(template = "pivomod:empty5")
    public void millGrindsMalt(GameTestHelper helper) {
        MillBlockEntity be = place(helper, ModBlocks.MILL, MillBlockEntity.class);
        be.setItem(MillBlockEntity.SLOT_INPUT, new ItemStack(ModItems.MALT, 2));
        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == MillBlockEntity.STAGE_WORKING, "mill should start working");
        tick(be, helper, 60);
        helper.assertTrue(be.getItem(MillBlockEntity.SLOT_OUTPUT).getCount() == 1, "first crushed malt expected");
        helper.assertTrue(be.getItem(MillBlockEntity.SLOT_INPUT).getCount() == 1, "one malt left");
        tick(be, helper, 62);
        helper.assertTrue(be.getItem(MillBlockEntity.SLOT_OUTPUT).is(ModItems.CRUSHED_MALT), "output is crushed malt");
        helper.assertTrue(be.getItem(MillBlockEntity.SLOT_OUTPUT).getCount() == 2, "two crushed malt expected");
        helper.assertTrue(be.getItem(MillBlockEntity.SLOT_INPUT).isEmpty(), "input must be empty");
        helper.succeed();
    }

    // ------------------------------------------------------------------ mash tun

    @GameTest(template = "pivomod:empty5", timeoutTicks = 200)
    public void mashTunCycle(GameTestHelper helper) {
        helper.assertTrue(MashTunBlockEntity.conversionRate(65.0F) == 1.0F, "65 C is optimal");
        helper.assertTrue(MashTunBlockEntity.conversionRate(61.0F) == 0.5F, "61 C is half speed");
        helper.assertTrue(MashTunBlockEntity.conversionRate(70.0F) == 0.5F, "70 C is half speed");
        helper.assertTrue(MashTunBlockEntity.conversionRate(59.0F) == 0.0F, "59 C stalls");
        helper.assertTrue(MashTunBlockEntity.conversionRate(71.0F) == 0.0F, "71 C stalls");

        MashTunBlockEntity be = place(helper, ModBlocks.MASH_TUN, MashTunBlockEntity.class);
        be.lockAmbientForTest(15.0F);
        be.setItem(MashTunBlockEntity.SLOT_MALT, new ItemStack(ModItems.CRUSHED_MALT));
        be.setItem(MashTunBlockEntity.SLOT_WATER, new ItemStack(Items.WATER_BUCKET));
        be.setItem(MashTunBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 8));

        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_HEATING, "should start heating, stage=" + be.getStage());
        helper.assertTrue(be.getItem(MashTunBlockEntity.SLOT_BUCKET_OUT).is(Items.BUCKET), "empty bucket must be returned");

        int guard = 0;
        while (be.getStage() == MashTunBlockEntity.STAGE_HEATING && guard++ < 4000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_READY, "should be ready to mash, stage=" + be.getStage() + " temp=" + be.getTemperature());
        helper.assertTrue(be.getTemperature() >= 60.0F, "strike temperature reached");

        helper.assertTrue(be.doughIn(), "doughIn must succeed in READY");
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_MASHING, "should be mashing");

        guard = 0;
        while (be.getStage() == MashTunBlockEntity.STAGE_MASHING && guard++ < 8000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_LAUTERING, "should be lautering, stage=" + be.getStage() + " conversion=" + be.getConversion());

        tick(be, helper, 1202);
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_IDLE, "should be idle after unloading, stage=" + be.getStage());

        ItemStack wort = be.getItem(MashTunBlockEntity.SLOT_WORT_OUT);
        helper.assertTrue(wort.is(ModItems.WORT_BUCKET), "wort bucket expected, got " + wort);
        WortData data = wort.get(ModComponents.WORT_DATA);
        helper.assertTrue(data != null && data.grains().getOrDefault(BeerStyles.GRAIN_PALE_MALT, 0) == 1, "wort data must contain 1 pale malt");
        helper.assertTrue(be.getItem(MashTunBlockEntity.SLOT_SPENT_GRAIN_OUT).is(ModItems.SPENT_GRAIN), "spent grain expected");
        helper.assertTrue(be.getItem(MashTunBlockEntity.SLOT_SPENT_GRAIN_OUT).getCount() == 2, "2 spent grain expected");
        helper.succeed();
    }

    // ------------------------------------------------------------------ kettle

    @GameTest(template = "pivomod:empty5", timeoutTicks = 300)
    public void kettleCycle(GameTestHelper helper) {
        KettleBlockEntity be = place(helper, ModBlocks.KETTLE, KettleBlockEntity.class);
        be.lockAmbientForTest(15.0F);
        ItemStack wort = new ItemStack(ModItems.WORT_BUCKET);
        wort.set(ModComponents.WORT_DATA, WortData.of(BeerStyles.GRAIN_PALE_MALT, 1));
        be.setItem(KettleBlockEntity.SLOT_WORT_IN, wort);
        be.setItem(KettleBlockEntity.SLOT_HOPS, new ItemStack(ModItems.HOPS, 2));
        be.setItem(KettleBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 8));

        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_HEATING, "kettle should start heating, stage=" + be.getStage());
        helper.assertTrue(be.getItem(KettleBlockEntity.SLOT_BUCKET_OUT).is(Items.BUCKET), "empty bucket must be returned");
        helper.assertTrue(be.getItem(KettleBlockEntity.SLOT_HOPS).getCount() == 2, "hops not yet consumed");

        int guard = 0;
        while (be.getStage() == KettleBlockEntity.STAGE_HEATING && guard++ < 5000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_BOILING, "kettle should boil, stage=" + be.getStage() + " temp=" + be.getTemperature());
        helper.assertTrue(be.getItem(KettleBlockEntity.SLOT_HOPS).getCount() == 1, "first hop consumed as bittering at boil start");
        helper.assertTrue(be.getBatch().totalEarlyHops() == 1, "early hops recorded in batch");

        while (be.getStage() == KettleBlockEntity.STAGE_BOILING && guard++ < 15000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_COOLING, "kettle should cool, stage=" + be.getStage());
        helper.assertTrue(be.getItem(KettleBlockEntity.SLOT_HOPS).isEmpty(), "second hop consumed as aroma at 80%");
        helper.assertTrue(be.getBatch().totalLateHops() == 1, "late hops recorded in batch");

        while (be.getStage() != KettleBlockEntity.STAGE_IDLE && guard++ < 25000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_IDLE, "kettle should unload and go idle, stage=" + be.getStage());
        helper.assertTrue(be.getTemperature() <= KettleBlockEntity.PITCH_TEMP, "wort chilled to pitching temperature");

        ItemStack cooled = be.getItem(KettleBlockEntity.SLOT_COOLED_OUT);
        helper.assertTrue(cooled.is(ModItems.COOLED_WORT_BUCKET), "cooled wort bucket expected, got " + cooled);
        HoppedWortData data = cooled.get(ModComponents.HOPPED_WORT_DATA);
        helper.assertTrue(data != null
                && data.grains().getOrDefault(BeerStyles.GRAIN_PALE_MALT, 0) == 1
                && data.totalEarlyHops() == 1
                && data.totalLateHops() == 1
                && data.totalSpices() == 0, "hopped wort data must contain malt, early and late hops");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5", timeoutTicks = 300)
    public void kettleWorksWithoutHopsAndAddsSpice(GameTestHelper helper) {
        KettleBlockEntity be = place(helper, ModBlocks.KETTLE, KettleBlockEntity.class);
        be.lockAmbientForTest(15.0F);
        ItemStack wort = new ItemStack(ModItems.WORT_BUCKET);
        wort.set(ModComponents.WORT_DATA, WortData.of(BeerStyles.GRAIN_PALE_MALT, 1));
        be.setItem(KettleBlockEntity.SLOT_WORT_IN, wort);
        be.setItem(KettleBlockEntity.SLOT_SPICES, new ItemStack(ModItems.CORIANDER, 2));
        be.setItem(KettleBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 8));

        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_HEATING, "kettle should start heating without hops");

        int guard = 0;
        while (be.getStage() == KettleBlockEntity.STAGE_HEATING && guard++ < 5000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_BOILING, "kettle should boil without hops, stage=" + be.getStage());
        helper.assertTrue(be.getBatch().totalEarlyHops() == 0, "no hops means no bittering addition");

        tick(be, helper, 1);
        helper.assertTrue(be.getBatch().spices().getOrDefault(BeerSpices.CORIANDER_ID, 0) == 1, "spice must be recorded in batch");
        helper.assertTrue(be.getItem(KettleBlockEntity.SLOT_SPICES).getCount() == 1, "exactly one pinch of spice consumed");

        while (be.getStage() == KettleBlockEntity.STAGE_BOILING && guard++ < 15000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_COOLING, "kettle should cool without hops");
        helper.assertTrue(be.getBatch().totalLateHops() == 0, "no hops means no aroma addition");

        while (be.getStage() != KettleBlockEntity.STAGE_IDLE && guard++ < 25000) {
            tick(be, helper, 1);
        }
        ItemStack boiled = be.getItem(KettleBlockEntity.SLOT_COOLED_OUT);
        helper.assertTrue(boiled.is(ModItems.COOLED_WORT_BUCKET), "boiled wort bucket expected, got " + boiled);
        HoppedWortData data = boiled.get(ModComponents.HOPPED_WORT_DATA);
        helper.assertTrue(data != null
                && data.totalEarlyHops() == 0
                && data.totalLateHops() == 0
                && data.spices().getOrDefault(BeerSpices.CORIANDER_ID, 0) == 1,
                "boiled wort without hops keeps the spice");
        helper.assertTrue(BeerStyles.resolve(data, false) == BeerStyles.HOMEBREW, "no hops = home brew");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void spicesChangeBeerAppearanceAndFlowToBottle(GameTestHelper helper) {
        int base = BeerStyles.color(BeerStyles.PALE_ALE_ID, null);
        int coriander = BeerStyles.color(BeerStyles.PALE_ALE_ID, BeerSpices.CORIANDER_ID);
        int orange = BeerStyles.color(BeerStyles.PALE_ALE_ID, BeerSpices.ORANGE_PEEL_ID);
        int juniper = BeerStyles.color(BeerStyles.PALE_ALE_ID, BeerSpices.JUNIPER_BERRIES_ID);
        helper.assertTrue(coriander != base && orange != base && juniper != base, "every spice must change the beer colour");
        helper.assertTrue(coriander != orange && orange != juniper && coriander != juniper, "spices must give distinct colours");
        helper.assertTrue(BeerStyles.srm(BeerStyles.PALE_ALE, BeerSpices.CORIANDER_ID) < BeerStyles.PALE_ALE.srm(), "coriander makes the beer lighter");
        helper.assertTrue(BeerStyles.srm(BeerStyles.PALE_ALE, BeerSpices.JUNIPER_BERRIES_ID) > BeerStyles.PALE_ALE.srm(), "juniper makes the beer darker");
        HoppedWortData spiced = sampleWort().withSpice(BeerSpices.CORIANDER_ID, 1);
        helper.assertTrue(BeerStyles.resolve(spiced, false) == BeerStyles.PALE_ALE, "spice keeps the pale ale style");

        BottlingTableBlockEntity table = place(helper, ModBlocks.BOTTLING_TABLE, BottlingTableBlockEntity.class);
        ItemStack green = new ItemStack(ModItems.GREEN_BEER_BUCKET);
        green.set(ModComponents.GREEN_BEER_DATA, new GreenBeerData(spiced, false));
        table.setItem(BottlingTableBlockEntity.SLOT_GREEN_BEER_IN, green);
        table.setItem(BottlingTableBlockEntity.SLOT_SUGAR, new ItemStack(Items.SUGAR));
        table.setItem(BottlingTableBlockEntity.SLOT_BOTTLES, new ItemStack(ModItems.EMPTY_BOTTLE, 2));
        tick(table, helper, 205);

        ItemStack out = table.getItem(BottlingTableBlockEntity.SLOT_BOTTLES_OUT);
        BeerData data = out.get(ModComponents.BEER_DATA);
        helper.assertTrue(data != null && data.style().equals(BeerStyles.PALE_ALE_ID)
                && BeerSpices.CORIANDER_ID.equals(out.get(ModComponents.BEER_SPICE)),
                "bottle must keep the spice from the boil in its own component");
        var paleAlePredicate = net.minecraft.core.component.DataComponentPredicate.builder()
                .expect(ModComponents.BEER_DATA, new BeerData(BeerStyles.PALE_ALE_ID, 0L, BeerData.BOTTLE_VOLUME))
                .build();
        ItemStack readyBottle = new ItemStack(ModItems.BEER_BOTTLE);
        com.pivomod.item.AbstractBeerContainerItem.withBeer(readyBottle, data.ready(), BeerSpices.CORIANDER_ID);
        helper.assertTrue(paleAlePredicate.test(readyBottle), "conditioned spiced bottle keeps matching pale ale");
        BeerBottleItem.PourResult pour = BeerBottleItem.pourOneGlass(readyBottle, data.ready());
        helper.assertTrue(pour != null, "ready spiced bottle must pour");
        BeerData glassData = pour.glassFilled().get(ModComponents.BEER_DATA);
        BeerData restData = pour.bottleAfter().get(ModComponents.BEER_DATA);
        helper.assertTrue(glassData != null && BeerSpices.CORIANDER_ID.equals(pour.glassFilled().get(ModComponents.BEER_SPICE)),
                "glass must keep the spice");
        helper.assertTrue(restData != null && restData.volumeMl() == BeerData.GLASS_VOLUME
                && BeerSpices.CORIANDER_ID.equals(pour.bottleAfter().get(ModComponents.BEER_SPICE)),
                "half bottle must keep the spice");
        helper.succeed();
    }

    // ------------------------------------------------------------------ fermenter

    @GameTest(template = "pivomod:empty5")
    public void fermenterCycle(GameTestHelper helper) {
        helper.assertTrue(Fermentation.TOP.rate(20.0F) == 1.0F, "20 C is optimal");
        helper.assertTrue(Fermentation.TOP.rate(17.0F) == 0.5F, "17 C is half speed");
        helper.assertTrue(Fermentation.TOP.rate(23.0F) == 0.5F, "23 C is half speed");
        helper.assertTrue(Fermentation.TOP.rate(15.0F) == 0.0F, "15 C stalls");
        helper.assertTrue(Fermentation.TOP.rate(26.0F) == 0.0F, "26 C stalls");

        FermenterBlockEntity be = place(helper, ModBlocks.FERMENTER, FermenterBlockEntity.class);
        be.lockAmbientForTest(17.0F); // vessel temperature while fermenting = 20.5 C
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, sampleCooledWort());
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));

        helper.assertTrue(be.startBatch(), "start button accepted");
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_FERMENTING, "fermenter should start, stage=" + be.getStage());
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_BUCKET_OUT).is(Items.BUCKET), "empty bucket returned");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_TOP).isEmpty(), "yeast consumed");
        helper.assertTrue(Math.abs(be.currentTemperature() - 20.5F) < 0.01F, "vessel self-heats by 3.5 C: " + be.currentTemperature());

        tick(be, helper, 100);
        helper.assertTrue(be.getProgress() >= 100.0F, "fermentation must progress at 20.5 C, progress=" + be.getProgress());

        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, Fermentation.TOP.duration - 1.0F, 0, false, sampleWort());
        tick(be, helper, 3);
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_IDLE, "fermenter should unload and go idle, stage=" + be.getStage());

        ItemStack green = be.getItem(FermenterBlockEntity.SLOT_GREEN_BEER_OUT);
        helper.assertTrue(green.is(ModItems.GREEN_BEER_BUCKET), "green beer bucket expected, got " + green);
        GreenBeerData data = green.get(ModComponents.GREEN_BEER_DATA);
        helper.assertTrue(data != null && !data.spoiled(), "batch must not be spoiled");
        helper.assertTrue(BeerStyles.resolve(data.wort(), data.spoiled(), data.bottomFermentation()) == BeerStyles.PALE_ALE, "pale ale expected for the full recipe");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_YEAST_OUT).is(ModItems.ALE_YEAST), "yeast must be harvested back");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void manualBottomFermentation(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess();
        var be = place(helper, ModBlocks.FERMENTER, FermenterBlockEntity.class);
        be.lockAmbientForTest(17.0F);
        be.setItem(FermenterBlockEntity.SLOT_TOP, sampleCooledWort());
        helper.assertTrue(!be.startBatch(), "wort alone cannot start");
        helper.assertTrue(!be.canPlaceItem(FermenterBlockEntity.SLOT_BOTTOM, sampleCooledWort()), "no duplicate wort");
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, new ItemStack(ModItems.ALE_YEAST));
        tick(be, helper, 50);
        var saved = be.saveWithoutMetadata(registry);
        be.clearContent();
        be.loadWithComponents(saved, registry);
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_IDLE && be.getItem(FermenterBlockEntity.SLOT_TOP)
                .is(ModItems.COOLED_WORT_BUCKET), "unstarted wort must remain in the fermenter");
        be.setItem(FermenterBlockEntity.SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET, 16));
        helper.assertTrue(!be.startBatch(), "no space for bucket");
        be.setItem(FermenterBlockEntity.SLOT_BUCKET_OUT, ItemStack.EMPTY);
        helper.assertTrue(be.startBatch(), "bottom yeast starts a lager");
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, sampleCooledWort());
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));
        helper.assertTrue(!be.startBatch(), "repeated click cannot restart or consume next batch");
        tick(be, helper, 20);
        helper.assertTrue(be.getProgress() == 0, "lager must stall at ale temperature");
        be.lockAmbientForTest(10.5F);
        tick(be, helper, 10);
        helper.assertTrue(be.getProgress() == 5, "14 C is half speed");
        be.lockAmbientForTest(6.5F);
        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, Fermentation.BOTTOM.duration - 1, 0, false, be.getBatch());
        var active = be.saveWithoutMetadata(registry);
        be.loadWithComponents(active, registry);
        tick(be, helper, 4);
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_IDLE, "next batch waits for another click");
        var green = be.getItem(FermenterBlockEntity.SLOT_GREEN_BEER_OUT).copy();
        var batch = green.get(ModComponents.GREEN_BEER_DATA);
        helper.assertTrue(batch != null && batch.bottomFermentation() && batch.wort().equals(sampleWort()), "lager keeps wort and mode");

        var table = place(helper, ModBlocks.BOTTLING_TABLE, BottlingTableBlockEntity.class);
        table.setItem(BottlingTableBlockEntity.SLOT_GREEN_BEER_IN, green);
        table.setItem(BottlingTableBlockEntity.SLOT_SUGAR, new ItemStack(Items.SUGAR));
        table.setItem(BottlingTableBlockEntity.SLOT_BOTTLES, new ItemStack(ModItems.EMPTY_BOTTLE, 2));
        tick(table, helper, 10);
        var bottling = table.saveWithoutMetadata(registry);
        table.clearContent();
        table.loadWithComponents(bottling, registry);
        tick(table, helper, 200);
        var beer = table.getItem(BottlingTableBlockEntity.SLOT_BOTTLES_OUT).get(ModComponents.BEER_DATA);
        helper.assertTrue(beer != null && beer.style().equals(BeerStyles.PALE_LAGER_ID), "bottled pale lager expected");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void fermenterOverheatSpoilsBatch(GameTestHelper helper) {
        FermenterBlockEntity be = place(helper, ModBlocks.FERMENTER, FermenterBlockEntity.class);
        be.lockAmbientForTest(28.0F); // vessel temperature while fermenting = 31.5 C (> 30 C)
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, sampleCooledWort());
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));

        helper.assertTrue(be.startBatch(), "start button accepted");
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_FERMENTING, "fermenter should start");
        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, 0.0F, FermenterBlockEntity.OVERHEAT_TICKS, false, sampleWort());
        tick(be, helper, 1);
        helper.assertTrue(be.isSpoiled(), "batch must spoil after 2000 ticks above 30 C");

        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, Fermentation.TOP.duration, FermenterBlockEntity.OVERHEAT_TICKS, true, sampleWort());
        tick(be, helper, 3);
        ItemStack green = be.getItem(FermenterBlockEntity.SLOT_GREEN_BEER_OUT);
        helper.assertTrue(green.is(ModItems.GREEN_BEER_BUCKET), "green beer bucket expected");
        GreenBeerData data = green.get(ModComponents.GREEN_BEER_DATA);
        helper.assertTrue(data != null && data.spoiled(), "green beer must be marked spoiled");
        helper.assertTrue(BeerStyles.resolve(data.wort(), data.spoiled(), data.bottomFermentation()) == BeerStyles.SPOILED, "spoiled style expected");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void styleMatching(GameTestHelper helper) {
        HoppedWortData pale = sampleWort();
        helper.assertTrue(BeerStyles.resolve(pale, false) == BeerStyles.PALE_ALE, "pale + early + late hops = pale ale");
        helper.assertTrue(BeerStyles.resolve(pale, true) == BeerStyles.SPOILED, "spoiled beats everything");
        HoppedWortData noLate = new HoppedWortData(pale.grains(), pale.earlyHops(), Map.of());
        helper.assertTrue(BeerStyles.resolve(noLate, false) == BeerStyles.HOMEBREW, "missing late hops = home brew");
        HoppedWortData noEarly = new HoppedWortData(pale.grains(), Map.of(), pale.lateHops());
        helper.assertTrue(BeerStyles.resolve(noEarly, false) == BeerStyles.HOMEBREW, "missing early hops = home brew");
        HoppedWortData otherGrain = new HoppedWortData(Map.of(Pivomod.id("barley"), 1), pale.earlyHops(), pale.lateHops());
        helper.assertTrue(BeerStyles.resolve(otherGrain, false) == BeerStyles.HOMEBREW, "unknown grain = home brew");
        helper.succeed();
    }

    // ------------------------------------------------------------------ bottling

    @GameTest(template = "pivomod:empty5")
    public void bottlingCycle(GameTestHelper helper) {
        BottlingTableBlockEntity be = place(helper, ModBlocks.BOTTLING_TABLE, BottlingTableBlockEntity.class);
        ItemStack green = new ItemStack(ModItems.GREEN_BEER_BUCKET);
        green.set(ModComponents.GREEN_BEER_DATA, new GreenBeerData(sampleWort(), false));
        be.setItem(BottlingTableBlockEntity.SLOT_GREEN_BEER_IN, green);
        be.setItem(BottlingTableBlockEntity.SLOT_SUGAR, new ItemStack(Items.SUGAR, 1));
        be.setItem(BottlingTableBlockEntity.SLOT_BOTTLES, new ItemStack(ModItems.EMPTY_BOTTLE, 2));

        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == BottlingTableBlockEntity.STAGE_RUNNING, "bottling should start");
        tick(be, helper, 205);
        helper.assertTrue(be.getStage() == BottlingTableBlockEntity.STAGE_IDLE, "bottling should finish");

        ItemStack out = be.getItem(BottlingTableBlockEntity.SLOT_BOTTLES_OUT);
        helper.assertTrue(out.is(ModItems.BEER_BOTTLE) && out.getCount() == 2, "2 beer bottles expected, got " + out);
        BeerData data = out.get(ModComponents.BEER_DATA);
        long now = helper.getLevel().getGameTime();
        helper.assertTrue(data != null, "beer data must be present");
        helper.assertTrue(data.style().equals(BeerStyles.PALE_ALE_ID), "style must be pale ale");
        helper.assertTrue(data.volumeMl() == BeerData.BOTTLE_VOLUME, "volume must be 500 ml");
        helper.assertTrue(data.isYoung() && data.readyAt() - now == BottlingTableBlockEntity.CONDITION_TICKS, "readyAt must be now + 36000, got " + (data.readyAt() - now));
        helper.assertTrue(be.getItem(BottlingTableBlockEntity.SLOT_BUCKET_OUT).is(Items.BUCKET), "empty bucket expected");
        helper.assertTrue(be.getItem(BottlingTableBlockEntity.SLOT_GREEN_BEER_IN).isEmpty(), "green beer consumed");
        helper.assertTrue(be.getItem(BottlingTableBlockEntity.SLOT_SUGAR).isEmpty(), "sugar consumed");
        helper.assertTrue(be.getItem(BottlingTableBlockEntity.SLOT_BOTTLES).isEmpty(), "bottles consumed");
        helper.succeed();
    }

    // ------------------------------------------------------------------ bottles, glasses, pouring

    @GameTest(template = "pivomod:empty5")
    public void pouringRecipe(GameTestHelper helper) {
        PouringRecipe recipe = new PouringRecipe(CraftingBookCategory.MISC);
        ItemStack bottle = new ItemStack(ModItems.BEER_BOTTLE);
        bottle.set(ModComponents.BEER_DATA, BeerData.fresh(BeerStyles.PALE_ALE_ID));
        List<ItemStack> items = new ArrayList<>(List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));
        items.set(0, bottle);
        items.set(1, new ItemStack(ModItems.EMPTY_GLASS));
        items.set(2, new ItemStack(ModItems.EMPTY_GLASS));
        CraftingInput input = CraftingInput.of(3, 3, items);

        helper.assertTrue(recipe.matches(input, helper.getLevel()), "full ready bottle + 2 empty glasses must match");
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.BEER_GLASS), "result must be a beer glass");
        BeerData resultData = result.get(ModComponents.BEER_DATA);
        helper.assertTrue(resultData != null && resultData.style().equals(BeerStyles.PALE_ALE_ID)
                && resultData.volumeMl() == BeerData.GLASS_VOLUME && resultData.readyAt() == 0L, "glass must hold 250 ml of pale ale");

        NonNullList<ItemStack> remaining = recipe.getRemainingItems(input);
        int glasses = 0;
        int emptyBottles = 0;
        for (ItemStack stack : remaining) {
            if (stack.is(ModItems.BEER_GLASS)) {
                glasses++;
                BeerData d = stack.get(ModComponents.BEER_DATA);
                helper.assertTrue(d != null && d.style().equals(BeerStyles.PALE_ALE_ID) && d.volumeMl() == BeerData.GLASS_VOLUME, "second glass must match");
            } else if (stack.is(ModItems.EMPTY_BOTTLE)) {
                emptyBottles++;
            }
        }
        helper.assertTrue(glasses == 1 && emptyBottles == 1, "remaining items must be 1 glass + 1 empty bottle, got glasses=" + glasses + " bottles=" + emptyBottles);

        // Young beer must not pour.
        ItemStack young = new ItemStack(ModItems.BEER_BOTTLE);
        young.set(ModComponents.BEER_DATA, new BeerData(BeerStyles.PALE_ALE_ID, helper.getLevel().getGameTime() + 5000L, BeerData.BOTTLE_VOLUME));
        List<ItemStack> youngItems = new ArrayList<>(items);
        youngItems.set(0, young);
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, youngItems), helper.getLevel()), "young beer must not pour");

        // A half-empty bottle must not use the workbench recipe (only in-hand pouring).
        ItemStack half = new ItemStack(ModItems.BEER_BOTTLE);
        half.set(ModComponents.BEER_DATA, new BeerData(BeerStyles.PALE_ALE_ID, 0L, 250));
        List<ItemStack> halfItems = new ArrayList<>(items);
        halfItems.set(0, half);
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, halfItems), helper.getLevel()), "a 250 ml bottle must not match the workbench recipe");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void beerMaturation(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long now = level.getGameTime();
        ItemStack stack = new ItemStack(ModItems.BEER_BOTTLE);
        stack.set(ModComponents.BEER_DATA, new BeerData(BeerStyles.PALE_ALE_ID, now + 200L, BeerData.BOTTLE_VOLUME));
        ModItems.BEER_BOTTLE.inventoryTick(stack, level, null, 0, false);
        helper.assertTrue(stack.get(ModComponents.BEER_DATA).isYoung(), "bottle must still be young before readyAt");

        stack.set(ModComponents.BEER_DATA, new BeerData(BeerStyles.PALE_ALE_ID, now - 1L, BeerData.BOTTLE_VOLUME));
        ModItems.BEER_BOTTLE.inventoryTick(stack, level, null, 0, false);
        BeerData ready = stack.get(ModComponents.BEER_DATA);
        helper.assertTrue(ready.readyAt() == 0L && ready.isReady(now), "bottle must become ready after readyAt");
        helper.assertTrue(ready.volumeMl() == BeerData.BOTTLE_VOLUME, "volume must be kept");
        helper.succeed();
    }

    // ------------------------------------------------------------------ drinking math

    @GameTest(template = "pivomod:empty5")
    public void pourGlassInHand(GameTestHelper helper) {
        ItemStack full = new ItemStack(ModItems.BEER_BOTTLE);
        full.set(ModComponents.BEER_DATA, BeerData.fresh(BeerStyles.PALE_ALE_ID));

        // 500 ml bottle -> 250 ml bottle + full glass
        BeerBottleItem.PourResult first = BeerBottleItem.pourOneGlass(full, full.get(ModComponents.BEER_DATA));
        helper.assertTrue(first != null, "a full bottle must pour");
        helper.assertTrue(first.bottleAfter().is(ModItems.BEER_BOTTLE), "half-empty bottle stays a bottle");
        BeerData halfData = first.bottleAfter().get(ModComponents.BEER_DATA);
        helper.assertTrue(halfData != null && halfData.volumeMl() == 250 && halfData.style().equals(BeerStyles.PALE_ALE_ID), "250 ml of pale ale must remain");
        helper.assertTrue(first.glassFilled().is(ModItems.BEER_GLASS), "glass must be filled");
        BeerData glassData = first.glassFilled().get(ModComponents.BEER_DATA);
        helper.assertTrue(glassData != null && glassData.volumeMl() == 250 && glassData.readyAt() == 0L && glassData.style().equals(BeerStyles.PALE_ALE_ID), "glass must hold 250 ml of ready pale ale");

        // 250 ml bottle -> empty bottle + full glass
        BeerBottleItem.PourResult second = BeerBottleItem.pourOneGlass(first.bottleAfter(), halfData);
        helper.assertTrue(second != null, "a half bottle must still pour one glass");
        helper.assertTrue(second.bottleAfter().is(ModItems.EMPTY_BOTTLE), "empty bottle expected after the second pour");
        helper.assertTrue(second.glassFilled().is(ModItems.BEER_GLASS), "second glass must be filled");

        // 125 ml bottle -> cannot pour a full glass
        ItemStack sip = new ItemStack(ModItems.BEER_BOTTLE);
        BeerData sipData = new BeerData(BeerStyles.PALE_ALE_ID, 0L, BeerData.SIP_VOLUME);
        sip.set(ModComponents.BEER_DATA, sipData);
        helper.assertTrue(BeerBottleItem.pourOneGlass(sip, sipData) == null, "125 ml is not enough for a 250 ml glass");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void drinkMath(GameTestHelper helper) {
        helper.assertTrue(Math.abs(DrinkMath.dose(4.5F, 125, false) - 0.25) < 1e-9, "sip = 0.25 dose");
        helper.assertTrue(Math.abs(DrinkMath.dose(4.5F, 250, false) - 0.5) < 1e-9, "glass = 0.5 dose");
        helper.assertTrue(Math.abs(DrinkMath.dose(4.5F, 500, false) - 1.0) < 1e-9, "bottle = 1.0 dose");
        helper.assertTrue(Math.abs(DrinkMath.dose(4.5F, 500, true) - 2.0) < 1e-9, "chug bottle = 2.0 doses");
        helper.assertTrue(Math.abs(DrinkMath.dose(3.2F, 500, false) - 0.7111111) < 1e-4, "home brew bottle = 0.711 dose");
        helper.assertTrue(Math.abs(DrinkMath.dose(3.2F, 500, true) - 1.4222222) < 1e-4, "home brew chug = 1.422 doses");
        helper.assertTrue(Math.abs(DrinkMath.dose(2.0F, 500, true) - 0.8888889) < 1e-4, "spoiled chug = 0.889 doses");

        helper.assertTrue(DrinkMath.levelFor(0.24) == -1, "below 0.25: no effect");
        helper.assertTrue(DrinkMath.levelFor(0.25) == 0, "0.25 -> level 0");
        helper.assertTrue(DrinkMath.levelFor(0.99) == 0, "0.99 -> level 0");
        helper.assertTrue(DrinkMath.levelFor(1.0) == 1, "1.0 -> level 1");
        helper.assertTrue(DrinkMath.levelFor(1.99) == 1, "1.99 -> level 1");
        helper.assertTrue(DrinkMath.levelFor(2.0) == 2, "2.0 -> level 2");
        helper.assertTrue(DrinkMath.levelFor(3.0) == 3, "3.0 -> level 3");
        helper.assertTrue(DrinkMath.levelFor(4.0) == 4, "4.0 -> level 4");
        helper.assertTrue(DrinkMath.levelFor(9.5) == 4, "capped at level 4");

        helper.assertTrue(DrinkMath.scaledDuration(400, 125, false) == 100, "sip speed = 5 s");
        helper.assertTrue(DrinkMath.scaledDuration(400, 250, false) == 200, "glass speed = 10 s");
        helper.assertTrue(DrinkMath.scaledDuration(400, 500, true) == 500, "chug speed = 25 s");
        helper.assertTrue(DrinkMath.scaledDuration(120, 250, true) == 75, "chug half bottle saturation = 3.75 s");
        helper.assertTrue(DrinkMath.scaledNutrition(3, 250) == 2, "glass nutrition = 2");
        helper.assertTrue(DrinkMath.scaledNutrition(3, 125) == 1, "sip nutrition = 1");
        helper.assertTrue(DrinkMath.scaledNutrition(2, 125) == 1, "home brew sip nutrition = 1");
        helper.assertTrue(Math.abs(DrinkMath.scaledSaturation(2.4F, 250) - 1.2F) < 1e-6, "glass saturation = 1.2");
        helper.assertTrue(DrinkMath.hangoverDuration(3.0) == 3000, "hangover 2:30 after level 3");
        helper.assertTrue(DrinkMath.hangoverDuration(3.99) == 3000, "hangover 2:30 below 4.0");
        helper.assertTrue(DrinkMath.hangoverDuration(4.0) == 6000, "hangover 5:00 after level 4");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void tutorialQuest(GameTestHelper helper) {
        IntPredicate none = bit -> false;
        Set<Item> items = new HashSet<>();

        // Nothing carried and no events: the quest sits on step 1.
        helper.assertTrue(TutorialEvents.resolve(0, 0, Set.of(), none) == 0, "empty start: step 1 pending");
        helper.assertTrue(TutorialSteps.active(0).id().equals("find_barley"), "step 1 is wild barley");

        // Events that arrive early are remembered, but never skip the current step.
        int allPlaces = TutorialSteps.BUILD_MALTHOUSE | TutorialSteps.BUILD_MILL | TutorialSteps.BUILD_MASH_TUN
                | TutorialSteps.BUILD_KETTLE | TutorialSteps.BUILD_FERMENTER | TutorialSteps.BUILD_BOTTLING;
        helper.assertTrue(TutorialEvents.resolve(0, allPlaces | TutorialSteps.DRINK_BEER, Set.of(), bit -> true) == 0,
                "flags alone do not skip step 1");

        // 1-3: ingredients
        items.add(ModItems.BARLEY_SEEDS);
        int done = TutorialEvents.resolve(0, 0, items, none);
        helper.assertTrue(done == TutorialSteps.FIND_BARLEY, "seeds -> step 1");
        Set<Item> coal = TutorialEvents.itemsOf(List.of(new ItemStack(Items.COAL)));
        helper.assertTrue(TutorialEvents.resolve(done, 0, coal, none) == done, "unrelated item changes nothing");
        items.add(ModItems.HOPS);
        done = TutorialEvents.resolve(done, 0, items, none);
        helper.assertTrue(done == (TutorialSteps.FIND_BARLEY | TutorialSteps.FIND_HOPS), "hops -> step 2");
        items.add(ModItems.BARLEY);
        done = TutorialEvents.resolve(done, 0, items, none);
        helper.assertTrue(done == (TutorialSteps.FIND_BARLEY | TutorialSteps.FIND_HOPS | TutorialSteps.GROW_BARLEY), "barley -> step 3");
        helper.assertTrue(TutorialSteps.active(done).id().equals("build_malthouse"), "step 4 is the malthouse");

        // 4: a pre-placed malthouse nearby counts as placed
        done = TutorialEvents.resolve(done, 0, items, bit -> bit == TutorialSteps.BUILD_MALTHOUSE);
        helper.assertTrue((done & TutorialSteps.BUILD_MALTHOUSE) != 0 && (done & TutorialSteps.MAKE_MALT) == 0, "nearby malthouse -> step 4");

        // 5: malt
        items.add(ModItems.MALT);
        done = TutorialEvents.resolve(done, 0, items, none);
        helper.assertTrue((done & TutorialSteps.MAKE_MALT) != 0 && (done & TutorialSteps.BUILD_MILL) == 0, "malt -> step 5");

        // 6: the mill placed earlier (flag set out of order) completes now; 7 waits for crushed malt
        int flags = TutorialSteps.BUILD_MILL;
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.BUILD_MILL) != 0 && (done & TutorialSteps.CRUSH_MALT) == 0, "early placement flag -> step 6");
        items.add(ModItems.CRUSHED_MALT);
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.CRUSH_MALT) != 0 && (done & TutorialSteps.BUILD_MASH_TUN) == 0, "crushed malt -> step 7");

        // 8-9: mash tun nearby, then wort
        done = TutorialEvents.resolve(done, flags, items, bit -> bit == TutorialSteps.BUILD_MASH_TUN);
        helper.assertTrue((done & TutorialSteps.BUILD_MASH_TUN) != 0 && (done & TutorialSteps.MAKE_WORT) == 0, "nearby mash tun -> step 8");
        items.add(ModItems.WORT_BUCKET);
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.MAKE_WORT) != 0, "wort -> step 9");

        // 10-11: kettle placement flag, then cooled wort
        flags |= TutorialSteps.BUILD_KETTLE;
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.BUILD_KETTLE) != 0 && (done & TutorialSteps.BOIL_WORT) == 0, "kettle flag -> step 10");
        items.add(ModItems.COOLED_WORT_BUCKET);
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.BOIL_WORT) != 0, "cooled wort -> step 11");

        // 12-14: fermenter nearby, yeast, green beer
        done = TutorialEvents.resolve(done, flags, items, bit -> bit == TutorialSteps.BUILD_FERMENTER);
        helper.assertTrue((done & TutorialSteps.BUILD_FERMENTER) != 0 && (done & TutorialSteps.MAKE_YEAST) == 0, "nearby fermenter -> step 12");
        items.add(ModItems.ALE_YEAST);
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.MAKE_YEAST) != 0 && (done & TutorialSteps.FERMENT_BEER) == 0, "yeast -> step 13");
        items.add(ModItems.GREEN_BEER_BUCKET);
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.FERMENT_BEER) != 0, "green beer -> step 14");

        // 15-16: bottling table flag, then a bottle
        flags |= TutorialSteps.BUILD_BOTTLING;
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.BUILD_BOTTLING) != 0 && (done & TutorialSteps.BOTTLE_BEER) == 0, "bottling table flag -> step 15");
        items.add(ModItems.BEER_BOTTLE);
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue((done & TutorialSteps.BOTTLE_BEER) != 0, "bottle -> step 16");
        helper.assertTrue(done == (TutorialSteps.ALL & ~TutorialSteps.DRINK_BEER), "holding a bottle does not count as drinking");
        helper.assertTrue(TutorialSteps.active(done).id().equals("drink_beer"), "step 17 is the first sip");

        // 17: only the drink flag completes the quest
        flags |= TutorialSteps.DRINK_BEER;
        done = TutorialEvents.resolve(done, flags, items, none);
        helper.assertTrue(done == TutorialSteps.ALL, "drinking completes the quest");
        helper.assertTrue(TutorialSteps.active(done) == null, "no active step after the quest");

        // A finished glass in hand proves every earlier step at once, but still not the final sip.
        int fromGlass = TutorialEvents.resolve(0, 0, Set.of(ModItems.BEER_GLASS), none);
        helper.assertTrue(fromGlass == (TutorialSteps.ALL & ~TutorialSteps.DRINK_BEER), "a glass of beer proves steps 1-16");
        helper.assertTrue(TutorialSteps.chapterDone("guide_serving", TutorialSteps.ALL), "serving chapter done");
        helper.assertTrue(TutorialSteps.chapterActive("guide_serving", TutorialSteps.ALL & ~TutorialSteps.DRINK_BEER), "serving chapter active before the sip");
        helper.assertTrue(TutorialSteps.doneCount(TutorialSteps.ALL) == 17, "17 steps in total");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void tutorialReplay(GameTestHelper helper) {
        // A replay accepts only fresh evidence (flags) of the current run, strictly in order.
        helper.assertTrue(TutorialEvents.resolveReplay(0, 0) == 0, "replay starts at step 1");
        int early = TutorialSteps.BUILD_MALTHOUSE | TutorialSteps.MAKE_MALT | TutorialSteps.DRINK_BEER;
        helper.assertTrue(TutorialEvents.resolveReplay(0, early) == 0, "early replay flags do not skip step 1");
        int done = TutorialEvents.resolveReplay(0, TutorialSteps.FIND_BARLEY);
        helper.assertTrue(done == TutorialSteps.FIND_BARLEY, "fresh seeds -> step 1 in replay");
        helper.assertTrue(TutorialEvents.resolveReplay(done, TutorialSteps.FIND_BARLEY | TutorialSteps.FIND_HOPS)
                == (TutorialSteps.FIND_BARLEY | TutorialSteps.FIND_HOPS), "fresh hops -> step 2 in replay");
        // Old stock / nearby machines are not passed in at all: without fresh flags nothing moves.
        int allFlags = 0;
        for (TutorialSteps.Step step : TutorialSteps.STEPS) {
            allFlags |= step.bit();
        }
        helper.assertTrue(TutorialEvents.resolveReplay(done, allFlags) == TutorialSteps.ALL, "fresh flags complete replay");
        helper.assertTrue(TutorialEvents.resolveReplay(0, TutorialSteps.GROW_BARLEY) == 0,
                "harvesting before finding plants does not skip earlier steps");
        int afterHarvest = TutorialEvents.resolveReplay(
                TutorialSteps.FIND_BARLEY | TutorialSteps.FIND_HOPS, TutorialSteps.GROW_BARLEY);
        helper.assertTrue(afterHarvest == (TutorialSteps.FIND_BARLEY | TutorialSteps.FIND_HOPS | TutorialSteps.GROW_BARLEY),
                "harvested barley completes step 3 only after steps 1-2");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void starterBookGivenOnFirstAppearance(GameTestHelper helper) {
        // Joining the level fires the same login hook as a real player's first appearance.
        var player = helper.makeMockServerPlayerInLevel();
        TutorialState state = player.getAttachedOrCreate(com.pivomod.registry.ModAttachments.TUTORIAL);
        helper.assertTrue(state.bookGiven, "first appearance must mark the starter book as given");
        int books = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.BREWERS_BOOK)) books += stack.getCount();
        }
        helper.assertTrue(books == 1, "exactly one starter book in inventory after first appearance, got " + books);
        helper.assertTrue(!TutorialEvents.grantStarterBook(player, state), "second login must not give a duplicate");
        helper.assertTrue(books(player) == 1, "no duplicate starter book after a repeated login");

        // A legacy state without the flag but with a book already in inventory must not add a second one.
        TutorialState legacyState = new TutorialState();
        helper.assertTrue(!TutorialEvents.grantStarterBook(player, legacyState), "existing owner gets no duplicate");
        helper.assertTrue(legacyState.bookGiven, "existing owner is marked as having the book");
        helper.assertTrue(books(player) == 1, "existing owner keeps exactly one book");

        var json = TutorialState.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE,
                new TutorialState(1, 2, false, true)).result().orElseThrow();
        TutorialState restored = TutorialState.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json)
                .result().orElseThrow();
        helper.assertTrue(restored.bookGiven && restored.done == 1 && restored.flags == 2, "bookGiven persists in the attachment codec");
        player.discard();
        helper.succeed();
    }

    private static int books(net.minecraft.server.level.ServerPlayer player) {
        int books = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.BREWERS_BOOK)) books += stack.getCount();
        }
        if (player.getOffhandItem().is(ModItems.BREWERS_BOOK)) books += player.getOffhandItem().getCount();
        return books;
    }

    @GameTest(template = "pivomod:empty5")
    public void orangeTreeGrowsFromSapling(GameTestHelper helper) {
        BlockPos base = helper.absolutePos(POS);
        helper.getLevel().setBlockAndUpdate(base.below(), Blocks.DIRT.defaultBlockState());
        helper.getLevel().setBlockAndUpdate(base, ModBlocks.ORANGE_SAPLING.defaultBlockState());
        BlockState sapling = helper.getLevel().getBlockState(base);
        ((com.pivomod.block.OrangeSaplingBlock) sapling.getBlock()).performBonemeal(
                helper.getLevel(), net.minecraft.util.RandomSource.create(42), base, sapling);
        helper.assertTrue(helper.getLevel().getBlockState(base).is(ModBlocks.ORANGE_LOG),
                "orange sapling must grow into an orange log trunk");
        boolean leaves = false;
        for (int dy = 0; dy <= 6 && !leaves; dy++) {
            for (int dx = -2; dx <= 2 && !leaves; dx++) {
                for (int dz = -2; dz <= 2 && !leaves; dz++) {
                    if (helper.getLevel().getBlockState(base.offset(dx, dy, dz)).is(ModBlocks.ORANGE_LEAVES)) {
                        leaves = true;
                    }
                }
            }
        }
        helper.assertTrue(leaves, "orange tree must have a leaf canopy");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void orangeJuiceAndPeelRecipe(GameTestHelper helper) {
        OrangeJuiceRecipe recipe = new OrangeJuiceRecipe(CraftingBookCategory.MISC);
        List<ItemStack> items = new ArrayList<>(List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));
        items.set(0, new ItemStack(ModItems.ORANGE, 2));
        items.set(1, new ItemStack(ModItems.ORANGE, 3));
        items.set(2, new ItemStack(ModItems.EMPTY_BOTTLE));
        CraftingInput input = CraftingInput.of(3, 3, items);
        helper.assertTrue(recipe.matches(input, helper.getLevel()), "5 oranges + empty bottle must match");
        helper.assertTrue(recipe.canCraftInDimensions(3, 3) && !recipe.canCraftInDimensions(2, 2), "recipe needs a 3x3 grid");
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.ORANGE_JUICE) && result.getCount() == 1, "one bottle of orange juice expected");
        int peels = 0;
        for (ItemStack stack : recipe.getRemainingItems(input)) {
            if (stack.is(ModItems.ORANGE_PEEL)) {
                peels += stack.getCount();
            }
        }
        helper.assertTrue(peels == 3, "3 orange peels must remain in the grid, got " + peels);

        List<ItemStack> tooFew = new ArrayList<>(items);
        tooFew.set(0, new ItemStack(ModItems.ORANGE, 1));
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, tooFew), helper.getLevel()), "4 oranges must not match");
        List<ItemStack> noBottle = new ArrayList<>(items);
        noBottle.set(2, ItemStack.EMPTY);
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, noBottle), helper.getLevel()), "juice needs an empty bottle");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void craftingRecipesLoaded(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("ale_yeast", "bottling_table", "brewers_book", "coriander", "empty_bottle",
                "empty_glass", "fermenter", "juniper_berries", "kettle", "malthouse", "mash_paddle", "mash_tun",
                "mill", "orange_juice", "pouring_beer_glass", "thermometer")) {
            helper.assertTrue(recipes.byKey(Pivomod.id(id)).isPresent(), "Missing recipe " + id);
        }
        helper.assertFalse(recipes.byKey(Pivomod.id("orange_peel")).isPresent(), "old illogical peel recipe must be removed");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void wildPlantsGrowInTheirBiomes(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        for (String id : List.of("wild_barley", "wild_hops", "orange_tree")) {
            var key = ResourceKey.create(Registries.PLACED_FEATURE, Pivomod.id(id));
            var feature = access.registryOrThrow(Registries.PLACED_FEATURE).getHolderOrThrow(key);
            helper.assertTrue(feature.value().placement().stream().anyMatch(HeightmapPlacement.class::isInstance),
                    "Missing surface placement for " + id);
        }
        helper.assertTrue(biomeHasFeature(access, Biomes.PLAINS, "orange_tree"), "Orange trees should grow on plains");
        helper.assertTrue(biomeHasFeature(access, Biomes.FOREST, "orange_tree"), "Orange trees should grow in forests");
        helper.assertTrue(biomeHasFeature(access, Biomes.SAVANNA, "orange_tree"), "Orange trees should grow on savanna");
        helper.assertTrue(biomeHasFeature(access, Biomes.PLAINS, "wild_barley"), "Wild barley should grow on plains");
        helper.assertTrue(biomeHasFeature(access, Biomes.SAVANNA, "wild_barley"), "Wild barley should grow on savanna");
        helper.assertTrue(!biomeHasFeature(access, Biomes.MEADOW, "wild_barley"), "Wild barley should not grow on meadows");
        helper.assertTrue(!biomeHasFeature(access, Biomes.PLAINS, "wild_hops"), "Wild hops should not grow on plains");
        for (var biome : List.of(Biomes.FOREST, Biomes.MEADOW, Biomes.SWAMP, Biomes.RIVER)) {
            helper.assertTrue(biomeHasFeature(access, biome, "wild_hops"), "Wild hops should grow in " + biome.location());
        }
        helper.succeed();
    }

    private static boolean biomeHasFeature(net.minecraft.core.RegistryAccess access, ResourceKey<Biome> biomeKey, String featureId) {
        var biome = access.registryOrThrow(Registries.BIOME).getHolderOrThrow(biomeKey).value();
        var features = biome.getGenerationSettings().features()
                .get(GenerationStep.Decoration.VEGETAL_DECORATION.ordinal());
        var feature = access.registryOrThrow(Registries.PLACED_FEATURE)
                .getHolderOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Pivomod.id(featureId)));
        return features.contains(feature);
    }
}
