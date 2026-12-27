package com.pivomod.registry;

import com.pivomod.Pivomod;
import com.pivomod.worldgen.OrangeTreeFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModFeatures {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    public static final Feature<NoneFeatureConfiguration> ORANGE_TREE = Registry.register(
            BuiltInRegistries.FEATURE, Pivomod.id("orange_tree"),
            new OrangeTreeFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }
}
