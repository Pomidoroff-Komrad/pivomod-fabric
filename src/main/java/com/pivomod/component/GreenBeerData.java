package com.pivomod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Unconditioned beer that left the fermenter. */
public record GreenBeerData(HoppedWortData wort, boolean spoiled, boolean bottomFermentation) {
    public GreenBeerData(HoppedWortData wort, boolean spoiled) {
        this(wort, spoiled, false);
    }

    public static final GreenBeerData EMPTY = new GreenBeerData(HoppedWortData.EMPTY, false);

    public static final Codec<GreenBeerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            HoppedWortData.CODEC.fieldOf("wort").forGetter(GreenBeerData::wort),
            Codec.BOOL.optionalFieldOf("spoiled", false).forGetter(GreenBeerData::spoiled),
            Codec.BOOL.optionalFieldOf("bottom_fermentation", false).forGetter(GreenBeerData::bottomFermentation)
    ).apply(instance, GreenBeerData::new));
}
