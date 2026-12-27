package com.pivomod.temp;

/** Thermal behaviour of a heated machine: see README.md */
public record ThermalProfile(float heatDelta, float heatSpeed, float cooling, float maxTemp) {
}
