package com.pivomod.drink;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Player's alcohol state, stored as the {@code pivomod:alcohol} data attachment.
 * All values are in "standard drinks" (500 ml of 4.5% beer = 1.0) unless noted otherwise.
 */
public class AlcoholState {
    public static final double LEVEL_TIPSY = 0.25;
    public static final double LEVEL_BUZZED = 1.0;
    public static final double LEVEL_DRUNK = 2.0;
    public static final double LEVEL_WASTED = 3.0;
    public static final double LEVEL_HAMMERED = 4.0;
    public static final int MAX_LEVEL = 4;

    public static final Codec<AlcoholState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.optionalFieldOf("dose", 0.0).forGetter(state -> state.dose),
            Codec.DOUBLE.optionalFieldOf("peak_dose", 0.0).forGetter(state -> state.peakDose),
            Codec.INT.optionalFieldOf("last_level", -1).forGetter(state -> state.lastLevel)
    ).apply(instance, AlcoholState::new));

    public double dose;
    public double peakDose;
    public int lastLevel = -1;

    public AlcoholState() {
    }

    public AlcoholState(double dose, double peakDose, int lastLevel) {
        this.dose = dose;
        this.peakDose = peakDose;
        this.lastLevel = lastLevel;
    }
}
