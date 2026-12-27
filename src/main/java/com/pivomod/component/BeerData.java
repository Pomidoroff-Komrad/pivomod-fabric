package com.pivomod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

/**
 * Data carried by beer bottles and glasses.
 *
 * @param style    id of the beer style (see {@link com.pivomod.beer.BeerStyles})
 * @param readyAt  game time at which the bottle finishes conditioning; 0 means ready now
 * @param volumeMl remaining volume in millilitres (bottle: 0..500, glass: 250)
 */
public record BeerData(ResourceLocation style, long readyAt, int volumeMl) {
    public static final int BOTTLE_VOLUME = 500;
    public static final int GLASS_VOLUME = 250;
    public static final int SIP_VOLUME = 125;
    public static final int MAX_VOLUME = BOTTLE_VOLUME;

    public static final Codec<BeerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("style").forGetter(BeerData::style),
            Codec.LONG.optionalFieldOf("ready_at", 0L).forGetter(BeerData::readyAt),
            Codec.INT.optionalFieldOf("volume", BOTTLE_VOLUME).forGetter(BeerData::volumeMl)
    ).apply(instance, BeerData::new));

    public boolean isReady(long gameTime) {
        return readyAt == 0L || gameTime >= readyAt;
    }

    /** True while the bottle is still conditioning according to the stored timestamp. */
    public boolean isYoung() {
        return readyAt > 0L;
    }

    public BeerData ready() {
        return new BeerData(style, 0L, volumeMl);
    }

    public BeerData withVolume(int newVolume) {
        return new BeerData(style, readyAt, newVolume);
    }

    public static BeerData fresh(ResourceLocation style) {
        return new BeerData(style, 0L, BOTTLE_VOLUME);
    }

    public static BeerData glass(ResourceLocation style) {
        return new BeerData(style, 0L, GLASS_VOLUME);
    }
}
