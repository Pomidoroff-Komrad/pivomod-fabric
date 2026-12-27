package com.pivomod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Unconditioned beer that left the fermenter. */
public record GreenBeerData(HoppedWortData wort, boolean spoiled) {
    public static final GreenBeerData EMPTY = new GreenBeerData(HoppedWortData.EMPTY, false);

    public static final Codec<GreenBeerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            HoppedWortData.CODEC.fieldOf("wort").forGetter(GreenBeerData::wort),
            Codec.BOOL.optionalFieldOf("spoiled", false).forGetter(GreenBeerData::spoiled)
    ).apply(instance, GreenBeerData::new));
}
