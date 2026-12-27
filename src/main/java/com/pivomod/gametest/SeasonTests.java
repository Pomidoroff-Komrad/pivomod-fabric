package com.pivomod.gametest;

import com.pivomod.registry.ModBlocks;
import com.pivomod.temp.TemperatureSystem;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.biome.Biomes;
import sereneseasons.api.season.Season.SubSeason;
import sereneseasons.init.ModFertility;
import sereneseasons.season.SeasonHandler;
import sereneseasons.season.SeasonHooks;
import sereneseasons.season.SeasonTime;

import java.util.List;

public class SeasonTests implements FabricGameTest {
    private static void setSeason(ServerLevel level, SubSeason season) {
        SeasonHandler.getSeasonSavedData(level).seasonCycleTicks = SeasonTime.ZERO.getSubSeasonDuration() * season.ordinal();
    }

    @GameTest(template = "pivomod:empty5")
    public void seasonalClimate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2)).atY(64);
        var data = SeasonHandler.getSeasonSavedData(level);
        int original = data.seasonCycleTicks;
        try {
            helper.assertTrue(level.getBiome(pos).is(Biomes.PLAINS), "Expected plains test world");
            setSeason(level, SubSeason.MID_SUMMER);
            float summer = TemperatureSystem.ambient(level, pos);
            float machine = TemperatureSystem.machineAmbient(level, pos);
            setSeason(level, SubSeason.MID_WINTER);
            float winter = TemperatureSystem.ambient(level, pos);
            helper.assertTrue(summer > winter, "Winter must be colder in the plains");
            helper.assertTrue(Math.abs(machine - TemperatureSystem.machineAmbient(level, pos)
                    - (summer - winter)) < 0.01f, "Machine and player must see the same climate change");
            for (SubSeason season : SubSeason.values()) {
                setSeason(level, season);
                float raw = SeasonHooks.getBiomeTemperatureInSeason(season, level.getBiome(pos), pos);
                helper.assertTrue(Math.abs(TemperatureSystem.biomeTemperature(level, pos) - (25 * raw - 5)) < 0.01f,
                        "Temperature must match Serene Seasons for " + season);
            }
        } finally {
            data.seasonCycleTicks = original;
        }
        helper.succeed();
    }

    @GameTest(template = "pivomod:empty5")
    public void seasonalFields(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Keep the entire fixture above Serene Seasons' underground exception in the flat test world.
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2)).atY(64);
        var data = SeasonHandler.getSeasonSavedData(level);
        int original = data.seasonCycleTicks;
        var random = RandomSource.create(123);
        var glass = pos.above(3);
        var oldRoof = level.getBlockState(glass);
        var oldSoil = level.getBlockState(pos.below());
        var oldPlant = level.getBlockState(pos);
        try {
            level.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
            for (CropBlock crop : List.<CropBlock>of(ModBlocks.BARLEY_CROP, ModBlocks.HOP_CROP)) {
                var seedling = crop.defaultBlockState();
                level.setBlockAndUpdate(pos, seedling);
                helper.assertTrue(ModFertility.isCrop(seedling), "Season tags missing for " + crop);
                setSeason(level, SubSeason.MID_WINTER);
                for (int i = 0; i < 256; i++) level.getBlockState(pos).randomTick(level, pos, random);
                helper.assertTrue(!crop.isValidBonemealTarget(level, pos, seedling), "Dormant plant accepts bone meal");
                crop.performBonemeal(level, random, pos, level.getBlockState(pos));
                helper.assertTrue(level.getBlockState(pos).equals(seedling), "Exposed crop grew during winter");
                level.setBlockAndUpdate(glass, Blocks.GLASS.defaultBlockState());
                crop.performBonemeal(level, random, pos, seedling);
                helper.assertTrue(crop.getAge(level.getBlockState(pos)) > 0, "Glass should allow growth for " + crop);
                level.setBlockAndUpdate(glass, oldRoof);
                setSeason(level, SubSeason.MID_SUMMER);
                level.setBlockAndUpdate(pos, seedling);
                for (int i = 0; i < 256; i++) level.getBlockState(pos).randomTick(level, pos, random);
                helper.assertTrue(crop.getAge(level.getBlockState(pos)) > 0, "No natural summer growth for " + crop);
                for (SubSeason season : List.of(SubSeason.MID_SPRING, SubSeason.MID_SUMMER, SubSeason.MID_AUTUMN)) {
                    setSeason(level, season);
                    level.setBlockAndUpdate(pos, seedling);
                    crop.performBonemeal(level, random, pos, seedling);
                    helper.assertTrue(crop.getAge(level.getBlockState(pos)) > 0, "No growth in " + season + " for " + crop);
                }
            }
        } finally {
            level.setBlockAndUpdate(glass, oldRoof);
            level.setBlockAndUpdate(pos, oldPlant);
            level.setBlockAndUpdate(pos.below(), oldSoil);
            data.seasonCycleTicks = original;
        }
        helper.succeed();
    }
}
