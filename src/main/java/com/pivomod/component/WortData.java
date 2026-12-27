package com.pivomod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

/** Grain bill of a batch of wort: grain ingredient id -> amount. */
public record WortData(Map<ResourceLocation, Integer> grains) {
    public static final WortData EMPTY = new WortData(Map.of());

    public static final Codec<WortData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).fieldOf("grains").forGetter(WortData::grains)
    ).apply(instance, WortData::new));

    public static WortData of(ResourceLocation grain, int amount) {
        Map<ResourceLocation, Integer> map = new LinkedHashMap<>();
        map.put(grain, amount);
        return new WortData(map);
    }
}
