package com.pivomod.drink;

/**
 * Pure math of drinking: doses, intoxication levels and portion scaling.
 * Mirrors README.md; covered by GameTests.
 */
public final class DrinkMath {
    /** Alcohol decay: 1.0 dose per 10 minutes (12 000 ticks). */
    public static final double DECAY_PER_TICK = 1.0 / 12000.0;
    /** Chugging a bottle doubles the dose. */
    public static final double CHUG_DOSE_MULTIPLIER = 2.0;
    /** Chugging also stretches bonus effects by 25%. */
    public static final double CHUG_DURATION_MULTIPLIER = 1.25;
    public static final double MAX_DOSE = 10.0;
    public static final double HANGOVER_THRESHOLD = 3.0;
    public static final double HEAVY_HANGOVER_THRESHOLD = 4.0;
    public static final int HANGOVER_TICKS = 3000;
    public static final int HEAVY_HANGOVER_TICKS = 6000;

    private DrinkMath() {
    }

    /** Intoxication level 0..4 for a dose, or -1 when below the first threshold. */
    public static int levelFor(double dose) {
        if (dose >= AlcoholState.LEVEL_HAMMERED) return 4;
        if (dose >= AlcoholState.LEVEL_WASTED) return 3;
        if (dose >= AlcoholState.LEVEL_DRUNK) return 2;
        if (dose >= AlcoholState.LEVEL_BUZZED) return 1;
        if (dose >= AlcoholState.LEVEL_TIPSY) return 0;
        return -1;
    }

    /** Dose added by a portion: (volume / 500) * (ABV / 4.5), doubled when chugged. */
    public static double dose(float abvPercent, int volumeMl, boolean chug) {
        double base = (volumeMl / 500.0) * (abvPercent / 4.5);
        return chug ? base * CHUG_DOSE_MULTIPLIER : base;
    }

    /** Bonus effect duration scaled by volume, and stretched by 25% when chugged. */
    public static int scaledDuration(int baseTicks, int volumeMl, boolean chug) {
        double factor = volumeMl / 500.0 * (chug ? CHUG_DURATION_MULTIPLIER : 1.0);
        return Math.max(1, (int) Math.round(baseTicks * factor));
    }

    /**
     * Nutrition granted when drinking a portion that leaves {@code volumeAfterMl} out of
     * {@code volumeBeforeMl}. Using the difference of rounded cumulative values means four
     * 125 ml sips give exactly as much food as drinking the whole bottle at once.
     */
    public static int scaledNutrition(int baseNutrition, int volumeBeforeMl, int volumeAfterMl) {
        return cumulativeNutrition(baseNutrition, volumeBeforeMl) - cumulativeNutrition(baseNutrition, volumeAfterMl);
    }

    private static int cumulativeNutrition(int baseNutrition, int volumeMl) {
        return (int) Math.ceil(baseNutrition * (Math.max(0, volumeMl) / 500.0));
    }

    /** Saturation scales with volume, not rounded. */
    public static float scaledSaturation(float baseSaturation, int volumeMl) {
        return (float) (baseSaturation * (volumeMl / 500.0));
    }

    /** Duration shown on the intoxication effect: time until sober. */
    public static int remainingTicks(double dose) {
        return (int) Math.ceil(Math.max(0.0, dose) * 12000.0);
    }

    public static int hangoverDuration(double peakDose) {
        return peakDose >= HEAVY_HANGOVER_THRESHOLD ? HEAVY_HANGOVER_TICKS : HANGOVER_TICKS;
    }
}
