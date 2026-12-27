package com.pivomod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/** Hopped and spiced wort: grain bill, bittering (early) hops, aroma (late) hops and spices. */
public record HoppedWortData(Map<ResourceLocation, Integer> grains,
                             Map<ResourceLocation, Integer> earlyHops,
                             Map<ResourceLocation, Integer> lateHops,
                             Map<ResourceLocation, Integer> spices) {
    public static final HoppedWortData EMPTY = new HoppedWortData(Map.of(), Map.of(), Map.of(), Map.of());

    public static final Codec<HoppedWortData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).fieldOf("grains").forGetter(HoppedWortData::grains),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("early_hops", Map.of()).forGetter(HoppedWortData::earlyHops),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("late_hops", Map.of()).forGetter(HoppedWortData::lateHops),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("spices", Map.of()).forGetter(HoppedWortData::spices)
    ).apply(instance, HoppedWortData::new));

    /** Backwards-compatible constructor for batches without spices. */
    public HoppedWortData(Map<ResourceLocation, Integer> grains,
                          Map<ResourceLocation, Integer> earlyHops,
                          Map<ResourceLocation, Integer> lateHops) {
        this(grains, earlyHops, lateHops, Map.of());
    }

    public static HoppedWortData fromWort(WortData wort) {
        return new HoppedWortData(wort.grains(), Map.of(), Map.of(), Map.of());
    }

    public HoppedWortData withEarlyHop(ResourceLocation hop, int amount) {
        return new HoppedWortData(grains, add(earlyHops, hop, amount), lateHops, spices);
    }

    public HoppedWortData withLateHop(ResourceLocation hop, int amount) {
        return new HoppedWortData(grains, earlyHops, add(lateHops, hop, amount), spices);
    }

    public HoppedWortData withSpice(ResourceLocation spice, int amount) {
        return new HoppedWortData(grains, earlyHops, lateHops, add(spices, spice, amount));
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

    public int totalSpices() {
        return total(spices);
    }

    /** The spice of this batch, or {@code null} when brewed without spice. */
    @Nullable
    public ResourceLocation primarySpice() {
        return spices.isEmpty() ? null : spices.keySet().iterator().next();
    }

    private static Map<ResourceLocation, Integer> add(Map<ResourceLocation, Integer> source, ResourceLocation key, int amount) {
        Map<ResourceLocation, Integer> copy = new LinkedHashMap<>(source);
        copy.merge(key, amount, Integer::sum);
        return copy;
    }
}
