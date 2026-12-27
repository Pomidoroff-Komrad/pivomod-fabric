package com.pivomod.machine.fermenter;

/** Temperature ranges are measured inside the vessel. Durations use game ticks. */
public enum Fermentation {
    TOP(18, 22, 16, 25, 60000),
    BOTTOM(8, 12, 6, 15, 96000);

    public final int optimalMin, optimalMax, duration;
    private final int min, max;

    Fermentation(int optimalMin, int optimalMax, int min, int max, int duration) {
        this.optimalMin = optimalMin;
        this.optimalMax = optimalMax;
        this.min = min;
        this.max = max;
        this.duration = duration;
    }

    public float rate(float temperature) {
        if (temperature < min || temperature > max) return 0.0F;
        return temperature >= optimalMin && temperature <= optimalMax ? 1.0F : 0.5F;
    }
}
