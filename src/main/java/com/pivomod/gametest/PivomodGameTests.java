package com.pivomod.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import com.pivomod.Pivomod;
import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyle;
import com.pivomod.beer.BeerStyles;
import com.pivomod.block.HeatLampBlock;
import com.pivomod.block.JuniperBushBlock;
import com.pivomod.component.BeerData;
import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.component.WortData;
import com.pivomod.drink.DrinkMath;
import com.pivomod.item.AbstractBeerContainerItem;
import com.pivomod.item.BeerBottleItem;
import com.pivomod.machine.MachineBlock;
import com.pivomod.machine.MachineBlockEntity;
import com.pivomod.machine.MachineFuels;
import com.pivomod.machine.bottling.BottlingTableBlockEntity;
import com.pivomod.machine.fermenter.Fermentation;
import com.pivomod.machine.fermenter.FermenterBlockEntity;
import com.pivomod.machine.fermenter.FermenterMenu;
import com.pivomod.machine.kettle.KettleBlockEntity;
import com.pivomod.machine.malthouse.MaltType;
import com.pivomod.machine.malthouse.MalthouseBlockEntity;
import com.pivomod.machine.mash.MashTunBlockEntity;
import com.pivomod.machine.mill.MillBlockEntity;
import com.pivomod.recipe.OrangeJuiceRecipe;
import com.pivomod.recipe.PouringRecipe;
import com.pivomod.recipe.RadlerRecipe;
import com.pivomod.registry.ModBlocks;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import com.pivomod.temp.TemperatureSystem;
import com.pivomod.tutorial.TutorialEvents;
import com.pivomod.tutorial.TutorialState;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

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
        BlockPos absolute = helper.absolutePos(POS);
        BlockState state = helper.getLevel().getBlockState(absolute);
        if (state.getBlock() instanceof MachineBlock machine) {
            machine.ensureParts(helper.getLevel(), absolute, state);
        }
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(absolute);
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
    public void machinesAreMultiblocks(GameTestHelper helper) {
        helper.assertTrue(ModBlocks.MALTHOUSE.partOffsets().size() == 4, "malthouse must be 2x2");
        helper.assertTrue(ModBlocks.MASH_TUN.partOffsets().size() == 4, "mash tun must be 2x2");
        helper.assertTrue(ModBlocks.KETTLE.partOffsets().size() == 4, "kettle must be 2x2");
        helper.assertTrue(ModBlocks.FERMENTER.partOffsets().size() == 4, "fermenter must be 2x2");
        helper.assertTrue(ModBlocks.MILL.partOffsets().size() == 2, "mill must be 2x1");
        helper.assertTrue(ModBlocks.BOTTLING_TABLE.partOffsets().size() == 2, "bottling table must be 2x1");

        MalthouseBlockEntity be = place(helper, ModBlocks.MALTHOUSE, MalthouseBlockEntity.class);
        ServerLevel level = helper.getLevel();
        BlockPos controller = helper.absolutePos(POS);
        BlockState controllerState = level.getBlockState(controller);
        List<BlockPos> parts = ModBlocks.MALTHOUSE.partPositions(controller, controllerState);
        helper.assertTrue(parts.size() == 4 && parts.get(0).equals(controller), "controller must be first part");
        for (int i = 1; i < parts.size(); i++) {
            BlockPos partPos = parts.get(i);
            BlockState part = level.getBlockState(partPos);
            helper.assertTrue(part.is(ModBlocks.MALTHOUSE) && part.getValue(MachineBlock.PART) == i,
                    "missing footprint part " + i + " at " + partPos + ": " + part);
            helper.assertTrue(controller.equals(ModBlocks.MALTHOUSE.getControllerPos(partPos, part)),
                    "part " + i + " must resolve to the controller");
            helper.assertTrue(part.getRenderShape() == net.minecraft.world.level.block.RenderShape.INVISIBLE,
                    "only the controller renders the model");
            helper.assertTrue(level.getBlockEntity(partPos) == null, "only the controller owns the block entity");
        }
        be.setItem(MalthouseBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 3));

        // Breaking an extension cell takes the whole machine down, drops exactly one machine
        // item and spills the contents once.
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        AABB area = new AABB(controller).inflate(6.0);
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
        BlockPos brokenPart = parts.get(3);
        BlockState partState = level.getBlockState(brokenPart);
        partState.getBlock().playerWillDestroy(level, brokenPart, partState, player);
        for (BlockPos partPos : parts) {
            helper.assertTrue(level.getBlockState(partPos).isAir(), "part must be cleared at " + partPos);
        }
        int machines = 0;
        int coal = 0;
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (drop.getItem().is(ModBlocks.MALTHOUSE.asItem())) machines += drop.getItem().getCount();
            if (drop.getItem().is(Items.COAL)) coal += drop.getItem().getCount();
            drop.discard();
        }
        helper.assertTrue(machines == 1, "expected exactly one malthouse drop, got " + machines);
        helper.assertTrue(coal == 3, "expected spilled fuel stack, got " + coal);
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void heatLampMountsOnAllSurfaces(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos rel = new BlockPos(2, 2, 2);
        BlockPos pos = helper.absolutePos(rel);
        // Solid support in every direction around the mounting cell.
        for (Direction dir : Direction.values()) {
            helper.setBlock(rel.relative(dir), Blocks.STONE_BRICKS);
        }
        helper.setBlock(rel, Blocks.AIR);
        for (Direction facing : Direction.values()) {
            BlockState lamp = ModBlocks.HEAT_LAMP.defaultBlockState().setValue(HeatLampBlock.FACING, facing);
            helper.setBlock(rel, lamp);
            helper.assertTrue(level.getBlockState(pos).getValue(HeatLampBlock.FACING) == facing,
                    "facing must persist for " + facing);
            helper.assertTrue(level.getBlockState(pos).canSurvive(level, pos),
                    "lamp must be supported on " + facing);
            helper.assertTrue(HeatLampBlock.lampLevel(level, pos.below(3)) == 1,
                    "mounted lamp must still count for crops for " + facing);
            // Remove the supporting block: the lamp pops off on the neighbor update.
            BlockPos support = helper.absolutePos(rel.relative(facing.getOpposite()));
            level.setBlockAndUpdate(support, Blocks.AIR.defaultBlockState());
            helper.assertTrue(level.getBlockState(pos).isAir(),
                    "lamp must break when its " + facing + " support is removed");
            helper.setBlock(rel.relative(facing.getOpposite()), Blocks.STONE_BRICKS);
            helper.setBlock(rel, Blocks.AIR);
        }
        helper.succeed();
    }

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

    @GameTest(template = "pivomod:empty5")
    public void malthouseKilnModes(GameTestHelper helper) {
        MalthouseBlockEntity be = place(helper, ModBlocks.MALTHOUSE, MalthouseBlockEntity.class);
        be.lockAmbientForTest(15.0F);
        helper.assertTrue(be.getMode() == MaltType.PALE, "default kiln mode is pale");
        helper.assertTrue(be.cycleMode() && be.getMode() == MaltType.DARK, "first click selects dark");
        helper.assertTrue(be.cycleMode() && be.getMode() == MaltType.ROASTED, "second click selects roasted");
        helper.assertTrue(be.cycleMode() && be.getMode() == MaltType.PALE, "third click returns to pale");
        helper.assertTrue(MalthouseBlockEntity.TIME_STEEP == 1200 && MalthouseBlockEntity.TIME_GERM == 2400,
                "steeping 1:00 and germination 2:00");
        helper.assertTrue(MaltType.PALE.durationTicks == 1200 && MaltType.DARK.durationTicks == 1500
                && MaltType.ROASTED.durationTicks == 1800, "kiln durations 1:00 / 1:15 / 1:30");
        helper.assertTrue(MaltType.PALE.maxTemp < MaltType.DARK.minTemp && MaltType.DARK.maxTemp < MaltType.ROASTED.minTemp,
                "kiln temperature ranges must not overlap");
        helper.assertTrue(TemperatureSystem.MIN_AMBIENT + MalthouseBlockEntity.PROFILE.heatDelta() >= MaltType.ROASTED.targetTemp,
                "even the coldest ambient must let the kiln reach the roasted target");

        be.setModeForTest(MaltType.DARK);
        be.setStageForTest(MalthouseBlockEntity.STAGE_KILNING, MaltType.DARK.durationTicks - 2, 1);
        be.setTemperature(95.0F);
        be.setItem(MalthouseBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 2));
        tick(be, helper, 1);
        helper.assertTrue(!be.cycleMode() && be.getMode() == MaltType.DARK, "mode is locked while the batch runs");
        tick(be, helper, 3);
        helper.assertTrue(be.getStage() == MalthouseBlockEntity.STAGE_IDLE, "dark batch should finish, stage=" + be.getStage());
        ItemStack dark = be.getItem(MalthouseBlockEntity.SLOT_MALT);
        helper.assertTrue(dark.is(ModItems.DARK_MALT) && dark.getCount() == 1, "dark malt expected, got " + dark);

        be.setModeForTest(MaltType.ROASTED);
        be.setStageForTest(MalthouseBlockEntity.STAGE_KILNING, MaltType.ROASTED.durationTicks - 2, 2);
        be.setTemperature(112.0F);
        tick(be, helper, 4);
        helper.assertTrue(be.getStage() == MalthouseBlockEntity.STAGE_OUTPUT, "roasted output must wait for the dark malt to be taken");
        helper.assertTrue(be.getItem(MalthouseBlockEntity.SLOT_MALT).is(ModItems.DARK_MALT), "dark malt stays untouched");
        be.setItem(MalthouseBlockEntity.SLOT_MALT, ItemStack.EMPTY);
        tick(be, helper, 2);
        helper.assertTrue(be.getStage() == MalthouseBlockEntity.STAGE_IDLE, "roasted batch should unload");
        ItemStack roasted = be.getItem(MalthouseBlockEntity.SLOT_MALT);
        helper.assertTrue(roasted.is(ModItems.ROASTED_MALT) && roasted.getCount() == 2, "2 roasted malt expected, got " + roasted);

        var registry = helper.getLevel().registryAccess();
        be.setModeForTest(MaltType.DARK);
        var saved = be.saveWithoutMetadata(registry);
        be.setModeForTest(MaltType.PALE);
        be.loadWithComponents(saved, registry);
        helper.assertTrue(be.getMode() == MaltType.DARK, "selected kiln mode must survive save/load");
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

        be.clearContent();
        be.setItem(MillBlockEntity.SLOT_INPUT, new ItemStack(ModItems.DARK_MALT, 1));
        tick(be, helper, 62);
        helper.assertTrue(be.getItem(MillBlockEntity.SLOT_OUTPUT).is(ModItems.CRUSHED_DARK_MALT), "dark malt crushes into crushed dark malt");
        be.clearContent();
        be.setItem(MillBlockEntity.SLOT_INPUT, new ItemStack(ModItems.ROASTED_MALT, 1));
        tick(be, helper, 62);
        helper.assertTrue(be.getItem(MillBlockEntity.SLOT_OUTPUT).is(ModItems.CRUSHED_ROASTED_MALT), "roasted malt crushes into crushed roasted malt");
        helper.assertTrue(!be.canPlaceItem(MillBlockEntity.SLOT_INPUT, new ItemStack(Items.WHEAT)), "mill takes only malt");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5", timeoutTicks = 300)
    public void mashTunMashesRoastedMalt(GameTestHelper helper) {
        MashTunBlockEntity be = place(helper, ModBlocks.MASH_TUN, MashTunBlockEntity.class);
        be.lockAmbientForTest(15.0F);
        be.setItem(MashTunBlockEntity.SLOT_MALT, new ItemStack(ModItems.CRUSHED_ROASTED_MALT));
        be.setItem(MashTunBlockEntity.SLOT_WATER, new ItemStack(Items.WATER_BUCKET));
        be.setItem(MashTunBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 8));

        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_HEATING, "mash tun must start with roasted malt");
        helper.assertTrue(be.getGrainType() == MaltType.ROASTED, "roasted grain type recorded at start");
        be.setTemperature(61.0F);
        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_MASHING,
                "mashing must start automatically at strike temperature, stage=" + be.getStage());
        int guard = 0;
        while (be.getStage() == MashTunBlockEntity.STAGE_MASHING && guard++ < 8000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_LAUTERING, "roasted mash must lauter, stage=" + be.getStage());
        tick(be, helper, MashTunBlockEntity.TIME_LAUTER + 2);
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_IDLE, "mash tun should unload, stage=" + be.getStage());
        ItemStack wort = be.getItem(MashTunBlockEntity.SLOT_WORT_OUT);
        WortData data = wort.get(ModComponents.WORT_DATA);
        helper.assertTrue(wort.is(ModItems.WORT_BUCKET) && data != null
                        && data.grains().size() == 1 && data.grains().getOrDefault(BeerStyles.GRAIN_ROASTED_MALT, 0) == 1,
                "roasted crushed malt must give roasted wort, got " + data);
        helper.assertTrue(MashTunBlockEntity.HOLD_TEMP >= MashTunBlockEntity.OPTIMAL_MIN
                        && MashTunBlockEntity.HOLD_TEMP <= MashTunBlockEntity.OPTIMAL_MAX,
                "the mash thermostat must hold inside the optimal 62-67 C range");
        helper.assertTrue(TemperatureSystem.MIN_AMBIENT + MashTunBlockEntity.PROFILE.heatDelta() >= MashTunBlockEntity.HOLD_TEMP,
                "the mash tun must reach its thermostat in the coldest ambient");
        helper.assertTrue(TemperatureSystem.MAX_AMBIENT < MashTunBlockEntity.OPTIMAL_MAX,
                "even the hottest ambient must stay below the stall temperature");

        // Coldest ambient: the tun still reaches strike temperature and starts mashing by itself.
        be.clearContent();
        be.setTemperature(TemperatureSystem.MIN_AMBIENT);
        be.lockAmbientForTest(TemperatureSystem.MIN_AMBIENT);
        be.setItem(MashTunBlockEntity.SLOT_MALT, new ItemStack(ModItems.CRUSHED_DARK_MALT));
        be.setItem(MashTunBlockEntity.SLOT_WATER, new ItemStack(Items.WATER_BUCKET));
        be.setItem(MashTunBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 8));
        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_HEATING, "cold tun starts heating");
        guard = 0;
        while (be.getStage() == MashTunBlockEntity.STAGE_HEATING && guard++ < 4000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_MASHING,
                "at -25 C ambient the thermostat must reach strike temperature and auto-start mashing, stage=" + be.getStage() + " temp=" + be.getTemperature());
        helper.assertTrue(be.getTemperature() >= MashTunBlockEntity.STRIKE_TEMP
                        && be.getTemperature() <= MashTunBlockEntity.RANGE_MAX,
                "thermostat keeps the mashing tun in the working range, temp=" + be.getTemperature());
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
        helper.assertTrue(be.getStage() == MashTunBlockEntity.STAGE_MASHING,
                "should start mashing automatically, stage=" + be.getStage() + " temp=" + be.getTemperature());
        helper.assertTrue(be.getTemperature() >= 60.0F, "strike temperature reached");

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

    @GameTest(template = "pivomod:empty5", timeoutTicks = 300)
    public void kettleBrewsIpaWithThreeHops(GameTestHelper helper) {
        KettleBlockEntity be = place(helper, ModBlocks.KETTLE, KettleBlockEntity.class);
        be.lockAmbientForTest(15.0F);
        ItemStack wort = new ItemStack(ModItems.WORT_BUCKET);
        wort.set(ModComponents.WORT_DATA, WortData.of(BeerStyles.GRAIN_PALE_MALT, 1));
        be.setItem(KettleBlockEntity.SLOT_WORT_IN, wort);
        be.setItem(KettleBlockEntity.SLOT_HOPS, new ItemStack(ModItems.HOPS, 3));
        be.setItem(KettleBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL, 8));

        tick(be, helper, 1);
        int guard = 0;
        while (be.getStage() == KettleBlockEntity.STAGE_HEATING && guard++ < 5000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_BOILING, "kettle should boil, stage=" + be.getStage());
        helper.assertTrue(be.getBatch().totalEarlyHops() == 2, "3 cones: two bittering hops at boil start, got " + be.getBatch().totalEarlyHops());
        helper.assertTrue(be.getItem(KettleBlockEntity.SLOT_HOPS).getCount() == 1, "one cone must stay for the aroma addition");
        helper.assertTrue(BeerStyles.resolve(be.getBatch(), false) == BeerStyles.HOMEBREW, "bittering hops alone are not a style");

        while (be.getStage() == KettleBlockEntity.STAGE_BOILING && guard++ < 15000) {
            tick(be, helper, 1);
        }
        helper.assertTrue(be.getStage() == KettleBlockEntity.STAGE_COOLING, "kettle should cool, stage=" + be.getStage());
        helper.assertTrue(be.getBatch().totalEarlyHops() == 2 && be.getBatch().totalLateHops() == 1, "IPA needs 2 early + 1 late hop");
        helper.assertTrue(BeerStyles.resolve(be.getBatch(), false) == BeerStyles.IPA, "3 hops + top fermentation = IPA");
        while (be.getStage() != KettleBlockEntity.STAGE_IDLE && guard++ < 25000) {
            tick(be, helper, 1);
        }
        HoppedWortData data = be.getItem(KettleBlockEntity.SLOT_COOLED_OUT).get(ModComponents.HOPPED_WORT_DATA);
        helper.assertTrue(data != null && data.totalEarlyHops() == 2 && data.totalLateHops() == 1, "IPA wort data must be kept");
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
        FermenterBlockEntity be = place(helper, ModBlocks.FERMENTER, FermenterBlockEntity.class);
        be.lockAmbientForTest(17.0F); // normal room temperature: vessel at 20.5 C
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, sampleCooledWort());
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));

        helper.assertTrue(be.startBatch(), "start button accepted");
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_FERMENTING, "fermenter should start, stage=" + be.getStage());
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_BUCKET_OUT).is(Items.BUCKET), "empty bucket returned");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_TOP).isEmpty(), "yeast consumed");

        tick(be, helper, 100);
        helper.assertTrue(be.getProgress() >= 100.0F, "fermentation must progress steadily, progress=" + be.getProgress());

        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, Fermentation.TOP.duration - 1.0F, sampleWort());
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
        helper.assertTrue(be.getProgress() == 20.0F, "lager progresses on its own, progress=" + be.getProgress());
        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, Fermentation.BOTTOM.duration - 1, be.getBatch());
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

        HoppedWortData ipa = new HoppedWortData(pale.grains(), Map.of(BeerStyles.HOP_HOPS, 2), pale.lateHops());
        helper.assertTrue(BeerStyles.resolve(ipa, false) == BeerStyles.IPA, "pale + 2 early + 1 late hops + top = IPA");
        helper.assertTrue(BeerStyles.resolve(ipa, false, true) == BeerStyles.PALE_LAGER, "bottom fermentation of triple-hopped pale wort = pale lager");
        helper.assertTrue(BeerStyles.resolve(ipa, true) == BeerStyles.SPOILED, "spoiled beats IPA");
        HoppedWortData roasted = new HoppedWortData(Map.of(BeerStyles.GRAIN_ROASTED_MALT, 1), pale.earlyHops(), pale.lateHops());
        helper.assertTrue(BeerStyles.resolve(roasted, false) == BeerStyles.STOUT, "roasted malt + hops + top = stout");
        helper.assertTrue(BeerStyles.resolve(roasted, false, true) == BeerStyles.HOMEBREW, "roasted malt + bottom fermentation is not a stout");
        HoppedWortData dark = new HoppedWortData(Map.of(BeerStyles.GRAIN_DARK_MALT, 1), pale.earlyHops(), pale.lateHops());
        helper.assertTrue(BeerStyles.resolve(dark, false) == BeerStyles.HOMEBREW, "dark malt has no style yet");
        helper.assertTrue(BeerStyles.resolve(pale, false, false, true) == BeerStyles.ORANGE_BEER, "2-hop pale wort + juice = Orange Beer");
        helper.assertTrue(BeerStyles.resolve(pale, false, true, true) == BeerStyles.ORANGE_BEER, "bottom-fermented orange beer too");
        helper.assertTrue(BeerStyles.resolve(ipa, false, false, true) == BeerStyles.IPA, "3-hop wort stays IPA; the juice is not part of the recipe");
        helper.assertTrue(BeerStyles.resolve(ipa, false, true, true) == BeerStyles.PALE_LAGER, "3-hop wort bottom-fermented stays pale lager");
        helper.assertTrue(BeerStyles.resolve(noLate, false, false, true) == BeerStyles.HOMEBREW, "juice alone does not make Orange Beer");
        helper.assertTrue(BeerStyles.resolve(pale, true, false, true) == BeerStyles.SPOILED, "spoiled orange beer stays spoiled");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void balanceInvariants(GameTestHelper helper) {
        // ABV ladder: session drinks below the pale ale yardstick, premium styles above it.
        helper.assertTrue(BeerStyles.RADLER.abv() < BeerStyles.HOMEBREW.abv()
                        && BeerStyles.HOMEBREW.abv() < BeerStyles.PALE_ALE.abv()
                        && BeerStyles.PALE_ALE.abv() == BeerStyles.PALE_LAGER.abv()
                        && BeerStyles.PALE_ALE.abv() < BeerStyles.STOUT.abv()
                        && BeerStyles.STOUT.abv() == BeerStyles.ORANGE_BEER.abv()
                        && BeerStyles.ORANGE_BEER.abv() < BeerStyles.IPA.abv(),
                "ABV must rise with the recipe tier");
        helper.assertTrue(BeerStyles.SPOILED.abv() <= BeerStyles.RADLER.abv(), "spoiled brew is the weakest drink");

        double paleDose = DrinkMath.dose(BeerStyles.PALE_ALE.abv(), BeerData.BOTTLE_VOLUME, false);
        double ipaDose = DrinkMath.dose(BeerStyles.IPA.abv(), BeerData.BOTTLE_VOLUME, false);
        double stoutDose = DrinkMath.dose(BeerStyles.STOUT.abv(), BeerData.BOTTLE_VOLUME, false);
        double radlerDose = DrinkMath.dose(BeerStyles.RADLER.abv(), BeerData.BOTTLE_VOLUME, false);
        helper.assertTrue(Math.abs(paleDose - 1.0) < 0.001, "a pale ale bottle is the 1.0 dose yardstick");
        helper.assertTrue(Math.abs(2 * radlerDose - paleDose) < 0.05, "two radlers carry about one pale ale worth of alcohol");
        helper.assertTrue(ipaDose > stoutDose && stoutDose > paleDose, "premium styles carry more alcohol");
        helper.assertTrue(DrinkMath.levelFor(ipaDose) == 1, "one IPA bottle is buzzed, not yet drunk");
        helper.assertTrue(DrinkMath.levelFor(DrinkMath.dose(BeerStyles.IPA.abv(), BeerData.BOTTLE_VOLUME, true)) == 2,
                "chugging an IPA reaches drunk but stays below wasted/hangover risk");
        helper.assertTrue(DrinkMath.levelFor(2 * paleDose) == 2 && DrinkMath.levelFor(2 * radlerDose) == 1,
                "two radlers stay below the drunk threshold while two ales do not");

        // Every style has a distinct role; premium recipes are worth their extra ingredient.
        helper.assertTrue(hasEffect(BeerStyles.IPA, MobEffects.DIG_SPEED), "IPA grants Haste");
        helper.assertTrue(hasEffect(BeerStyles.STOUT, MobEffects.DAMAGE_RESISTANCE), "Stout grants Resistance");
        helper.assertTrue(hasEffect(BeerStyles.ORANGE_BEER, MobEffects.REGENERATION), "Orange Beer grants Regeneration");
        helper.assertTrue(BeerStyles.PALE_ALE.bonusEffects().equals(BeerStyles.PALE_LAGER.bonusEffects()),
                "lager keeps the pale ale effects");
        helper.assertTrue(BeerStyles.HOMEBREW.bonusEffects().isEmpty(), "home brew has no bonus");
        helper.assertTrue(hasEffect(BeerStyles.SPOILED, MobEffects.HUNGER), "spoiled brew must have a downside");
        helper.assertTrue(hasEffect(BeerStyles.SPOILED, MobEffects.CONFUSION), "spoiled brew causes nausea");
        helper.assertTrue(hasEffect(BeerStyles.SPOILED, MobEffects.POISON), "spoiled brew poisons");
        helper.assertTrue(hasEffect(BeerStyles.SPOILED, MobEffects.WEAKNESS), "spoiled brew weakens");
        helper.assertTrue(hasEffect(BeerStyles.SPOILED, MobEffects.MOVEMENT_SLOWDOWN), "spoiled brew slows down");
        helper.assertTrue(totalEffectTicks(BeerStyles.IPA) > totalEffectTicks(BeerStyles.PALE_ALE), "IPA is a stronger reward than pale ale");
        helper.assertTrue(totalEffectTicks(BeerStyles.ORANGE_BEER) > totalEffectTicks(BeerStyles.PALE_ALE), "Orange Beer adds regeneration over pale ale");
        helper.assertTrue(BeerStyles.STOUT.nutrition() == 4 && BeerStyles.IPA.nutrition() == 4
                        && BeerStyles.ORANGE_BEER.nutrition() == 4 && BeerStyles.PALE_ALE.nutrition() == 3,
                "the 4.8%+ premium tier is heartier than pale ale");
        helper.assertTrue(BeerStyles.RADLER.nutrition() < BeerStyles.PALE_ALE.nutrition()
                        && BeerStyles.RADLER.abv() < BeerStyles.PALE_ALE.abv() * 0.6F,
                "radler is a lighter session drink");

        // Data hygiene: clean numbers, readable palette, effect tooltip helper.
        for (BeerStyle style : BeerStyles.all().values()) {
            helper.assertTrue(style.ibu() > 0 && style.srm() > 0 && style.nutrition() > 0 && style.saturation() > 0.0F,
                    style.id() + " must have positive stats");
            for (BeerStyle.BonusEffect effect : style.bonusEffects()) {
                helper.assertTrue(effect.durationTicks() > 0 && effect.durationTicks() % 20 == 0,
                        style.id() + " effect duration must be a positive whole number of seconds");
            }
        }
        List<BeerStyle> styles = List.copyOf(BeerStyles.all().values());
        for (int i = 0; i < styles.size(); i++) {
            for (int j = i + 1; j < styles.size(); j++) {
                helper.assertTrue(colourDistance(styles.get(i).color(), styles.get(j).color()) >= 30.0,
                        styles.get(i).id() + " and " + styles.get(j).id() + " colours are too similar");
            }
        }
        helper.assertTrue(orangeDominance(BeerStyles.ORANGE_BEER.color()) > orangeDominance(BeerStyles.PALE_ALE.color()) + 20,
                "Orange Beer must look clearly more orange than Pale Ale");
        helper.assertTrue(luma(BeerStyles.STOUT.color()) < luma(BeerStyles.IPA.color())
                        && luma(BeerStyles.IPA.color()) < luma(BeerStyles.PALE_ALE.color())
                        && luma(BeerStyles.PALE_ALE.color()) < luma(BeerStyles.PALE_LAGER.color())
                        && luma(BeerStyles.PALE_LAGER.color()) < luma(BeerStyles.RADLER.color()),
                "palette should read stout < IPA < pale ale < lager < radler in lightness");
        helper.assertTrue(AbstractBeerContainerItem.effectsLine(BeerStyles.HOMEBREW, 500).getString().isEmpty(),
                "home brew shows no effects line");
        helper.assertTrue(!AbstractBeerContainerItem.effectsLine(BeerStyles.IPA, 500).getString().isEmpty(),
                "IPA shows its effects in the tooltip");
        helper.assertTrue("30".equals(AbstractBeerContainerItem.secondsText(600))
                        && "12.5".equals(AbstractBeerContainerItem.secondsText(250)),
                "effect durations are formatted as clean seconds");
        helper.succeed();
    }

    private static boolean hasEffect(BeerStyle style, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        return style.bonusEffects().stream().anyMatch(bonus -> bonus.effect().value() == effect.value());
    }

    private static int totalEffectTicks(BeerStyle style) {
        return style.bonusEffects().stream().mapToInt(BeerStyle.BonusEffect::durationTicks).sum();
    }

    private static double colourDistance(int a, int b) {
        int dr = ((a >> 16) & 0xFF) - ((b >> 16) & 0xFF);
        int dg = ((a >> 8) & 0xFF) - ((b >> 8) & 0xFF);
        int db = (a & 0xFF) - (b & 0xFF);
        return Math.sqrt(dr * dr + dg * dg + db * db);
    }

    private static int orangeDominance(int color) {
        return ((color >> 16) & 0xFF) - (color & 0xFF);
    }

    private static int luma(int color) {
        return (((color >> 16) & 0xFF) * 299 + ((color >> 8) & 0xFF) * 587 + (color & 0xFF) * 114) / 1000;
    }

    @GameTest(template = "pivomod:empty5")
    public void fermenterOrangeJuiceMakesOrangeBeer(GameTestHelper helper) {
        FermenterBlockEntity be = place(helper, ModBlocks.FERMENTER, FermenterBlockEntity.class);
        be.lockAmbientForTest(17.0F);
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, sampleCooledWort());
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));
        be.setItem(FermenterBlockEntity.SLOT_JUICE, new ItemStack(ModItems.ORANGE_JUICE));
        int orangeIndex = new ArrayList<>(BeerStyles.all().keySet()).indexOf(BeerStyles.ORANGE_BEER_ID);
        helper.assertTrue(orangeIndex >= 0, "Orange Beer must be registered");
        helper.assertTrue(be.getData(FermenterBlockEntity.DATA_PREVIEW_STYLE) == orangeIndex, "preview must show Orange Beer");
        helper.assertTrue(be.startBatch(), "orange beer batch must start");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_JUICE).isEmpty(), "juice bottle consumed");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_BUCKET_OUT).is(Items.BUCKET), "empty wort bucket returned");
        helper.assertTrue(BeerStyles.resolve(be.getBatch(), false, false, true) == BeerStyles.ORANGE_BEER, "orange beer while fermenting");
        helper.assertTrue(be.getData(FermenterBlockEntity.DATA_PREVIEW_STYLE) == orangeIndex, "preview stays Orange Beer while fermenting");
        var registry = helper.getLevel().registryAccess();
        var saved = be.saveWithoutMetadata(registry);
        be.clearContent();
        be.loadWithComponents(saved, registry);
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_FERMENTING
                        && be.getData(FermenterBlockEntity.DATA_PREVIEW_STYLE) == orangeIndex,
                "orange juice flag and batch must survive save/load");
        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, Fermentation.TOP.duration - 1.0F, be.getBatch());
        tick(be, helper, 3);
        helper.assertTrue(be.getStage() == FermenterBlockEntity.STAGE_IDLE, "orange beer batch must unload, stage=" + be.getStage());
        GreenBeerData data = be.getItem(FermenterBlockEntity.SLOT_GREEN_BEER_OUT).get(ModComponents.GREEN_BEER_DATA);
        helper.assertTrue(data != null && data.orangeJuice(), "green beer keeps the orange juice flag");
        helper.assertTrue(BeerStyles.resolve(data.wort(), data.spoiled(), data.bottomFermentation(), data.orangeJuice()) == BeerStyles.ORANGE_BEER,
                "green beer must resolve Orange Beer");
        // A full output blocks the next batch up front instead of stalling after fermentation.
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, sampleCooledWort());
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));
        helper.assertTrue(!be.startBatch(), "cannot start a batch while the green beer output is occupied");

        // Bottom fermentation with juice works too.
        be.clearContent();
        be.setItem(FermenterBlockEntity.SLOT_TOP, sampleCooledWort());
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, new ItemStack(ModItems.ALE_YEAST));
        be.setItem(FermenterBlockEntity.SLOT_JUICE, new ItemStack(ModItems.ORANGE_JUICE));
        helper.assertTrue(be.startBatch(), "bottom-fermented orange beer must start");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_JUICE).isEmpty(), "juice consumed in both modes");
        be.setStageForTest(FermenterBlockEntity.STAGE_FERMENTING, Fermentation.BOTTOM.duration, be.getBatch());
        tick(be, helper, 3);
        GreenBeerData bottomData = be.getItem(FermenterBlockEntity.SLOT_GREEN_BEER_OUT).get(ModComponents.GREEN_BEER_DATA);
        helper.assertTrue(bottomData != null && bottomData.bottomFermentation() && bottomData.orangeJuice()
                        && BeerStyles.resolve(bottomData.wort(), false, true, true) == BeerStyles.ORANGE_BEER,
                "orange juice + bottom fermentation = Orange Beer");

        // Juice with a non-matching wort is not consumed.
        be.clearContent();
        HoppedWortData noHops = new HoppedWortData(Map.of(BeerStyles.GRAIN_PALE_MALT, 1), Map.of(), Map.of());
        ItemStack plainWort = new ItemStack(ModItems.COOLED_WORT_BUCKET);
        plainWort.set(ModComponents.HOPPED_WORT_DATA, noHops);
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, plainWort);
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));
        be.setItem(FermenterBlockEntity.SLOT_JUICE, new ItemStack(ModItems.ORANGE_JUICE));
        helper.assertTrue(be.startBatch(), "home brew batch starts");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_JUICE).is(ModItems.ORANGE_JUICE), "unused juice stays in the slot");
        helper.assertTrue(BeerStyles.resolve(be.getBatch(), false) == BeerStyles.HOMEBREW, "no hops stays home brew");

        // Three hop cones make IPA; the juice is not consumed because Orange Beer is a 2-hop recipe.
        be.setStageForTest(FermenterBlockEntity.STAGE_IDLE, 0.0F, HoppedWortData.EMPTY);
        be.clearContent();
        HoppedWortData ipaWort = new HoppedWortData(Map.of(BeerStyles.GRAIN_PALE_MALT, 1),
                Map.of(BeerStyles.HOP_HOPS, 2), Map.of(BeerStyles.HOP_HOPS, 1));
        ItemStack tripleHopped = new ItemStack(ModItems.COOLED_WORT_BUCKET);
        tripleHopped.set(ModComponents.HOPPED_WORT_DATA, ipaWort);
        be.setItem(FermenterBlockEntity.SLOT_BOTTOM, tripleHopped);
        be.setItem(FermenterBlockEntity.SLOT_TOP, new ItemStack(ModItems.ALE_YEAST));
        be.setItem(FermenterBlockEntity.SLOT_JUICE, new ItemStack(ModItems.ORANGE_JUICE));
        helper.assertTrue(be.startBatch(), "IPA batch starts");
        helper.assertTrue(be.getItem(FermenterBlockEntity.SLOT_JUICE).is(ModItems.ORANGE_JUICE), "juice is not wasted on an IPA recipe");
        helper.assertTrue(BeerStyles.resolve(be.getBatch(), false) == BeerStyles.IPA, "triple-hopped batch is IPA");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void radlerRecipeMixesPaleBeerAndOrangeJuice(GameTestHelper helper) {
        RadlerRecipe recipe = new RadlerRecipe(CraftingBookCategory.MISC);
        helper.assertTrue(!recipe.canCraftInDimensions(1, 1) && recipe.canCraftInDimensions(3, 3), "radler needs two cells");

        List<ItemStack> items = new ArrayList<>(List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));
        items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE), BeerData.fresh(BeerStyles.PALE_ALE_ID), null));
        items.set(1, new ItemStack(ModItems.ORANGE_JUICE));
        CraftingInput input = CraftingInput.of(3, 3, items);
        helper.assertTrue(recipe.matches(input, helper.getLevel()), "pale ale + orange juice must match");
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.BEER_BOTTLE) && result.getCount() == 2, "two radler bottles expected, got " + result);
        BeerData resultData = result.get(ModComponents.BEER_DATA);
        helper.assertTrue(resultData != null && resultData.style().equals(BeerStyles.RADLER_ID)
                && resultData.volumeMl() == BeerData.BOTTLE_VOLUME && resultData.readyAt() == 0L, "radler bottles must be full and ready");
        for (ItemStack remaining : recipe.getRemainingItems(input)) {
            helper.assertTrue(remaining.isEmpty(), "both bottles must be used for the two radler bottles, leftover: " + remaining);
        }
        helper.assertTrue(BeerStyles.RADLER.abv() < BeerStyles.PALE_ALE.abv(), "radler is lighter than pale ale");

        items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE), BeerData.fresh(BeerStyles.PALE_LAGER_ID), null));
        helper.assertTrue(recipe.matches(CraftingInput.of(3, 3, items), helper.getLevel()), "pale lager + orange juice must match");
        long now = helper.getLevel().getGameTime();
        if (now > 0L) {
            items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE),
                    new BeerData(BeerStyles.PALE_ALE_ID, now, BeerData.BOTTLE_VOLUME), null));
            helper.assertTrue(items.get(0).get(ModComponents.BEER_DATA).isYoung(), "test bottle keeps a stale young flag");
            helper.assertTrue(recipe.matches(CraftingInput.of(3, 3, items), helper.getLevel()),
                    "a pale ale that matured by the world clock must work even with a stale readyAt");
        }
        items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE), BeerData.fresh(BeerStyles.PALE_ALE_ID), BeerSpices.CORIANDER_ID));
        ItemStack spicedResult = recipe.assemble(CraftingInput.of(3, 3, items), helper.getLevel().registryAccess());
        helper.assertTrue(BeerSpices.CORIANDER_ID.equals(spicedResult.get(ModComponents.BEER_SPICE)), "radler must keep the spice of the original beer");
        items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE),
                new BeerData(BeerStyles.PALE_ALE_ID, 36000L, BeerData.BOTTLE_VOLUME), null));
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, items), helper.getLevel()), "young pale ale must not match");
        items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE), BeerData.fresh(BeerStyles.STOUT_ID), null));
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, items), helper.getLevel()), "stout must not match");
        items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE), BeerData.fresh(BeerStyles.IPA_ID), null));
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, items), helper.getLevel()), "IPA must not match");
        items.set(0, AbstractBeerContainerItem.withBeer(new ItemStack(ModItems.BEER_BOTTLE), BeerData.fresh(BeerStyles.PALE_ALE_ID), null));
        items.set(1, new ItemStack(ModItems.ORANGE_JUICE, 2));
        helper.assertTrue(!recipe.matches(CraftingInput.of(3, 3, items), helper.getLevel()), "exactly one juice bottle is needed");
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
        long now = helper.getLevel().getGameTime();
        if (now > 0L) {
            ItemStack staleReady = new ItemStack(ModItems.BEER_BOTTLE);
            staleReady.set(ModComponents.BEER_DATA, new BeerData(BeerStyles.PALE_ALE_ID, now, BeerData.BOTTLE_VOLUME));
            List<ItemStack> staleItems = new ArrayList<>(items);
            staleItems.set(0, staleReady);
            helper.assertTrue(staleReady.get(ModComponents.BEER_DATA).isYoung(), "test bottle keeps a stale young flag");
            helper.assertTrue(recipe.matches(CraftingInput.of(3, 3, staleItems), helper.getLevel()),
                    "a bottle that matured by the world clock must pour even with a stale readyAt");
        }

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
        helper.assertTrue(DrinkMath.scaledNutrition(3, 250, 0) == 2, "glass nutrition = 2");
        helper.assertTrue(DrinkMath.scaledNutrition(3, 500, 0) == 3, "whole pale ale bottle nutrition = 3");
        helper.assertTrue(DrinkMath.scaledNutrition(3, 500, 375) == 0
                && DrinkMath.scaledNutrition(3, 375, 250) == 1
                && DrinkMath.scaledNutrition(3, 250, 125) == 1
                && DrinkMath.scaledNutrition(3, 125, 0) == 1, "four sips must add up to 3 food like the whole bottle");
        helper.assertTrue(DrinkMath.scaledNutrition(2, 500, 375) + DrinkMath.scaledNutrition(2, 375, 250)
                + DrinkMath.scaledNutrition(2, 250, 125) + DrinkMath.scaledNutrition(2, 125, 0) == 2,
                "sips of a 2-food radler or home brew must add up to 2 food, not 4");
        helper.assertTrue(DrinkMath.scaledNutrition(2, 250, 0) == 1, "a glass of radler is 1 food");
        helper.assertTrue(Math.abs(DrinkMath.scaledSaturation(2.4F, 250) - 1.2F) < 1e-6, "glass saturation = 1.2");
        helper.assertTrue(Math.abs(DrinkMath.scaledSaturation(2.4F, 125) * 4 - 2.4F) < 1e-5, "sips conserve saturation");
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
        for (String recipe : List.of("malthouse", "ale_yeast", "mill", "thermometer", "heat_lamp")) {
            helper.assertTrue(player.getRecipeBook().contains(Pivomod.id(recipe)),
                    "crafting recipe must be visible in the crafting table recipe book: " + recipe);
        }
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
    public void machineWorkingStateTracksActivity(GameTestHelper helper) {
        MillBlockEntity be = place(helper, ModBlocks.MILL, MillBlockEntity.class);
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);
        helper.assertTrue(!level.getBlockState(pos).getValue(MachineBlock.WORKING),
                "idle mill must not be marked as working");
        be.setItem(MillBlockEntity.SLOT_INPUT, new ItemStack(ModItems.MALT));
        tick(be, helper, 1);
        helper.assertTrue(be.getStage() == MillBlockEntity.STAGE_WORKING, "mill must start working");
        helper.assertTrue(level.getBlockState(pos).getValue(MachineBlock.WORKING),
                "working mill must expose working=true for its animated model");
        tick(be, helper, MillBlockEntity.TIME_PER_ITEM);
        helper.assertTrue(be.getStage() == MillBlockEntity.STAGE_IDLE, "mill must finish after its work time");
        helper.assertTrue(!level.getBlockState(pos).getValue(MachineBlock.WORKING),
                "finished mill must clear working=false and return to the idle model");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void hopSeedsAndRhizomePlantHops(GameTestHelper helper) {
        helper.assertTrue(ModItems.HOP_SEEDS instanceof ItemNameBlockItem seedsItem
                && seedsItem.getBlock() == ModBlocks.HOP_CROP, "hop seeds must plant the hop crop");
        helper.assertTrue(ModItems.HOP_RHIZOME instanceof ItemNameBlockItem rhizomeItem
                && rhizomeItem.getBlock() == ModBlocks.HOP_CROP, "hop rhizome must still plant the hop crop");
        helper.assertTrue(ModBlocks.HOP_CROP.getStateDefinition().getProperty("quality") != null,
                "hop crop must keep the heat-lamp quality property");

        ServerLevel level = helper.getLevel();
        BlockPos rel = POS;
        BlockPos farmlandRel = rel.below();
        helper.setBlock(farmlandRel, Blocks.FARMLAND);
        helper.setBlock(rel, Blocks.AIR);
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.HOP_SEEDS, 2));
        BlockPos farmland = helper.absolutePos(farmlandRel);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(farmland), Direction.UP, farmland, false);
        ItemStack seeds = player.getMainHandItem();
        var result = seeds.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(result.consumesAction(), "using hop seeds on farmland must plant them");
        helper.assertTrue(level.getBlockState(helper.absolutePos(rel)).is(ModBlocks.HOP_CROP),
                "hop seeds must place a hop crop block");
        helper.assertTrue(seeds.getCount() == 1,
                "planting hop seeds must consume one seed, got " + seeds.getCount());
        player.discard();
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
                "empty_glass", "fermenter", "kettle", "malthouse", "mash_tun",
                "heat_lamp", "mill", "orange_juice", "pouring_beer_glass", "radler", "thermometer")) {
            helper.assertTrue(recipes.byKey(Pivomod.id(id)).isPresent(), "Missing recipe " + id);
        }
        helper.assertFalse(recipes.byKey(Pivomod.id("orange_peel")).isPresent(), "old illogical peel recipe must be removed");
        helper.assertFalse(recipes.byKey(Pivomod.id("juniper_berries")).isPresent(),
                "juniper berries must be picked from a juniper bush, not crafted");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void heatLampBoostsGrowthAndQuality(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos rel = POS;
        BlockPos pos = helper.absolutePos(rel);
        helper.setBlock(rel.below(), Blocks.FARMLAND);
        helper.setBlock(rel, ModBlocks.BARLEY_CROP);

        helper.assertTrue(HeatLampBlock.lampLevel(level, pos) == 0, "no lamp -> level 0");
        helper.assertTrue(TemperatureSystem.heatPoints(ModBlocks.HEAT_LAMP.defaultBlockState()) == HeatLampBlock.HEAT_POINTS,
                "heat lamp must report its heat to TemperatureSystem");
        helper.setBlock(rel.east(2), ModBlocks.HEAT_LAMP);
        helper.assertTrue(HeatLampBlock.lampLevel(level, pos) == 1, "one lamp in radius 4 -> level 1");
        BlockPos farLamp = pos.offset(5, 0, 0);
        level.setBlock(farLamp, ModBlocks.HEAT_LAMP.defaultBlockState(), Block.UPDATE_ALL);
        helper.assertTrue(HeatLampBlock.lampLevel(level, pos) == 1, "a lamp 5 blocks away must not count");
        level.setBlock(farLamp, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        helper.setBlock(rel.west(2), ModBlocks.HEAT_LAMP);
        helper.assertTrue(HeatLampBlock.lampLevel(level, pos) == 2, "two lamps -> level 2");

        IntegerProperty quality = (IntegerProperty) ModBlocks.BARLEY_CROP.getStateDefinition().getProperty("quality");
        helper.assertTrue(quality != null, "barley crop must expose the quality property");

        // Bone-meal style growth under one lamp gives quality 1.
        helper.setBlock(rel.west(2), Blocks.AIR);
        BlockState base = level.getBlockState(pos);
        ((CropBlock) base.getBlock()).growCrops(level, pos, base);
        BlockState grown = level.getBlockState(pos);
        helper.assertTrue(grown.getValue(CropBlock.AGE) > 0, "bonemeal growth advances the crop");
        helper.assertTrue(grown.getValue(quality) == 1, "growth under one lamp sets quality 1, got " + grown.getValue(quality));

        // Two lamps raise quality to 2 and the quality stays after the lamps are taken away.
        helper.setBlock(rel.west(1), ModBlocks.HEAT_LAMP);
        ((CropBlock) grown.getBlock()).growCrops(level, pos, grown);
        BlockState mature = level.getBlockState(pos);
        helper.assertTrue(mature.getValue(quality) == 2, "growth under two lamps sets quality 2");
        helper.setBlock(rel.east(2), Blocks.AIR);
        helper.setBlock(rel.west(1), Blocks.AIR);
        helper.assertTrue(HeatLampBlock.lampLevel(level, pos) == 0, "lamps removed");
        BlockState persisted = level.getBlockState(pos);
        helper.assertTrue(persisted.getValue(quality) == 2, "quality must stay after removing the lamps");

        // Harvest bonus: mature quality 2 barley gives +2 barley and +1 seed on top of vanilla loot.
        helper.setBlock(rel, ModBlocks.BARLEY_CROP);
        var player = helper.makeMockServerPlayerInLevel();
        AABB area = new AABB(pos).inflate(4.0);
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
        BlockState mature2 = ModBlocks.BARLEY_CROP.defaultBlockState()
                .setValue(CropBlock.AGE, 7).setValue(quality, 2);
        level.setBlock(pos, mature2, Block.UPDATE_ALL);
        ModBlocks.BARLEY_CROP.playerDestroy(level, player, pos, mature2, null, ItemStack.EMPTY);
        int barley = 0;
        int seeds = 0;
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, area)) {
            ItemStack stack = drop.getItem();
            if (stack.is(ModItems.BARLEY)) barley += stack.getCount();
            else if (stack.is(ModItems.BARLEY_SEEDS)) seeds += stack.getCount();
            drop.discard();
        }
        helper.assertTrue(barley >= 3, "quality 2 barley harvest: vanilla 1-3 + bonus 2, got " + barley);
        helper.assertTrue(seeds >= 2, "quality 2 barley harvest: vanilla 1-3 + bonus 1, got " + seeds);

        // Speed: under equal light (glass roof + glowstone) two lamps grow a crop faster than none.
        helper.setBlock(rel.above(2), Blocks.GLASS);
        BlockPos lightPos = pos.above(3);
        level.setBlock(lightPos, Blocks.GLOWSTONE.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(pos, ModBlocks.BARLEY_CROP.defaultBlockState(), Block.UPDATE_ALL);
        int noLampAge = randomGrow(level, pos);
        level.setBlock(pos, ModBlocks.BARLEY_CROP.defaultBlockState(), Block.UPDATE_ALL);
        helper.setBlock(rel.east(1), ModBlocks.HEAT_LAMP);
        helper.setBlock(rel.west(1), ModBlocks.HEAT_LAMP);
        int twoLampAge = randomGrow(level, pos);
        helper.assertTrue(twoLampAge > noLampAge,
                "two lamps must grow faster than no lamp under equal light: " + twoLampAge + " vs " + noLampAge);
        helper.succeed();
    }

    /** Runs 60 deterministic random ticks on the crop and returns its final age. */
    private static int randomGrow(ServerLevel level, BlockPos pos) {
        RandomSource random = RandomSource.create(20261227L);
        for (int i = 0; i < 60; i++) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof CropBlock) || state.getValue(CropBlock.AGE) >= CropBlock.MAX_AGE) {
                break;
            }
            state.randomTick(level, pos, random);
        }
        return level.getBlockState(pos).getValue(CropBlock.AGE);
    }

    @GameTest(template = "pivomod:empty5")
    public void advancementsLoaded(GameTestHelper helper) {
        var manager = helper.getLevel().getServer().getAdvancements();
        for (String id : List.of("root", "first_malt", "dark_malt", "roasted_malt", "crushed_malt", "pale_ale",
                "ipa", "stout", "orange_beer", "radler", "first_pint", "off_recipe")) {
            helper.assertTrue(manager.get(Pivomod.id(id)) != null, "Missing advancement pivomod:" + id);
        }
        long modAdvancements = manager.getAllAdvancements().stream()
                .filter(holder -> holder.id().getNamespace().equals(Pivomod.MOD_ID))
                .filter(holder -> !holder.id().getPath().startsWith("recipes/"))
                .count();
        helper.assertTrue(modAdvancements == 25, "Expected 25 pivomod advancements, got " + modAdvancements);
        helper.assertTrue(manager.get(Pivomod.id("recipes/malthouse")) != null, "Missing recipe advancement for malthouse");
        helper.assertTrue(manager.get(Pivomod.id("recipes/ale_yeast")) != null, "Missing recipe advancement for ale_yeast");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void menuSlotHintsFollowVisualOrder(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        FermenterMenu menu = new FermenterMenu(0, player.getInventory(),
                new SimpleContainer(FermenterBlockEntity.SIZE),
                new SimpleContainerData(FermenterBlockEntity.DATA_COUNT));
        helper.assertTrue(menu.getSlot(0).getContainerSlot() == FermenterBlockEntity.SLOT_BOTTOM, "menu slot 0 is the bottom input");
        helper.assertTrue(menu.getSlot(1).getContainerSlot() == FermenterBlockEntity.SLOT_TOP, "menu slot 1 is the top input");
        helper.assertTrue(menu.getSlot(2).getContainerSlot() == FermenterBlockEntity.SLOT_JUICE, "menu slot 2 is the juice slot");
        helper.assertTrue(menu.getSlot(2).x == FermenterMenu.JUICE_X + 1 && menu.getSlot(2).y == FermenterMenu.JUICE_Y + 1,
                "menu slot 2 sits on the top-middle frame");
        helper.assertTrue(menu.getSlot(3).getContainerSlot() == FermenterBlockEntity.SLOT_BUCKET_OUT, "menu slot 3 is the bucket output");
        helper.assertTrue(menu.getSlot(4).getContainerSlot() == FermenterBlockEntity.SLOT_GREEN_BEER_OUT, "menu slot 4 is the green beer output");
        helper.assertTrue(menu.getSlot(5).getContainerSlot() == FermenterBlockEntity.SLOT_YEAST_OUT, "menu slot 5 is the yeast output");
        helper.assertTrue(menu.slotHint(2).name().equals(Component.translatable("gui.pivomod.slot.fermenter.juice.name")),
                "juice hint must belong to menu slot 2");
        helper.assertTrue(menu.slotHint(3).name().equals(Component.translatable("gui.pivomod.slot.bucket.name")),
                "bucket hint must belong to menu slot 3");
        helper.assertTrue(menu.slotHint(4).name().equals(Component.translatable("gui.pivomod.slot.fermenter.green.name")),
                "green beer hint must belong to menu slot 4");
        helper.assertTrue(menu.slotHint(5).name().equals(Component.translatable("gui.pivomod.slot.fermenter.yeast_out.name")),
                "yeast hint must belong to menu slot 5");
        helper.assertTrue(menu.slotHint(6) == null, "player inventory slots have no machine hint");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void wildPlantsGrowInTheirBiomes(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        for (String id : List.of("wild_barley", "wild_hops", "juniper_bush", "orange_tree")) {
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
        helper.assertTrue(biomeHasFeature(access, Biomes.TAIGA, "juniper_bush"), "Juniper bushes should grow in taiga");
        helper.assertTrue(biomeHasFeature(access, Biomes.FOREST, "juniper_bush"), "Juniper bushes should grow in forests");
        helper.assertTrue(!biomeHasFeature(access, Biomes.PLAINS, "juniper_bush"),
                "Juniper bushes should not grow on plains");
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void juniperBushPickRegrowAndDrop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos rel = POS;
        BlockPos pos = helper.absolutePos(rel);
        helper.setBlock(rel.below(), Blocks.GRASS_BLOCK);
        helper.setBlock(rel, ModBlocks.JUNIPER_BUSH.defaultBlockState()
                .setValue(JuniperBushBlock.BERRIES, true));
        var player = helper.makeMockServerPlayerInLevel();
        AABB area = new AABB(pos).inflate(4.0);
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);

        helper.useBlock(rel, player);
        int picked = 0;
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (drop.getItem().is(ModItems.JUNIPER_BERRIES)) {
                picked += drop.getItem().getCount();
            }
            drop.discard();
        }
        helper.assertTrue(picked >= 2 && picked <= 3,
                "right-clicking a juniper bush must pick 2-3 berries, got " + picked);
        BlockState empty = level.getBlockState(pos);
        helper.assertTrue(!empty.getValue(JuniperBushBlock.BERRIES), "picked juniper bush must become empty");

        helper.useBlock(rel, player);
        int second = 0;
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (drop.getItem().is(ModItems.JUNIPER_BERRIES)) {
                second += drop.getItem().getCount();
            }
            drop.discard();
        }
        helper.assertTrue(second == 0, "an empty juniper bush must not give berries again, got " + second);

        // Bone meal brings the berries back at once; random ticks also regrow them over time.
        ModBlocks.JUNIPER_BUSH.performBonemeal(level, level.random, pos, empty);
        helper.assertTrue(level.getBlockState(pos).getValue(JuniperBushBlock.BERRIES),
                "bone meal must regrow juniper berries");
        level.setBlock(pos, empty, Block.UPDATE_ALL);
        RandomSource regrowRandom = RandomSource.create(20261228L);
        for (int i = 0; i < 32 && !level.getBlockState(pos).getValue(JuniperBushBlock.BERRIES); i++) {
            level.getBlockState(pos).randomTick(level, pos, regrowRandom);
        }
        helper.assertTrue(level.getBlockState(pos).getValue(JuniperBushBlock.BERRIES),
                "random ticks must regrow juniper berries");

        // Breaking a bush that still has berries drops 1-2 berries from its loot table.
        level.destroyBlock(pos, true);
        int broken = 0;
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (drop.getItem().is(ModItems.JUNIPER_BERRIES)) {
                broken += drop.getItem().getCount();
            }
            drop.discard();
        }
        helper.assertTrue(broken >= 1 && broken <= 2,
                "breaking a juniper bush with berries must drop 1-2 berries, got " + broken);
        player.discard();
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
