package com.pivomod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

/** Hopped wort: grain bill, bittering (early) hops and aroma (late) hops. */
public record HoppedWortData(Map<ResourceLocation, Integer> grains,
                             Map<ResourceLocation, Integer> earlyHops,
                             Map<ResourceLocation, Integer> lateHops) {
    public static final HoppedWortData EMPTY = new HoppedWortData(Map.of(), Map.of(), Map.of());

    public static final Codec<HoppedWortData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).fieldOf("grains").forGetter(HoppedWortData::grains),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("early_hops", Map.of()).forGetter(HoppedWortData::earlyHops),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("late_hops", Map.of()).forGetter(HoppedWortData::lateHops)
    ).apply(instance, HoppedWortData::new));

    public static HoppedWortData fromWort(WortData wort) {
        return new HoppedWortData(wort.grains(), Map.of(), Map.of());
    }

    public HoppedWortData withEarlyHop(ResourceLocation hop, int amount) {
        return new HoppedWortData(grains, add(earlyHops, hop, amount), lateHops);
    }

    public HoppedWortData withLateHop(ResourceLocation hop, int amount) {
        return new HoppedWortData(grains, earlyHops, add(lateHops, hop, amount));
    }

    public static int total(Map<ResourceLocation, Integer> map) {
        int sum = 0;
        for (int value : map.values()) {
            sum += value;
        }
        return sum;
    }

    public int totalEarlyHops() {
        return total(earlyHops);
    }

    public int totalLateHops() {
        return total(lateHops);
    }

    private static Map<ResourceLocation, Integer> add(Map<ResourceLocation, Integer> source, ResourceLocation key, int amount) {
        Map<ResourceLocation, Integer> copy = new LinkedHashMap<>(source);
        copy.merge(key, amount, Integer::sum);
        return copy;
    }
}
