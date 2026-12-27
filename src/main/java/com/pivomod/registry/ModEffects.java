package com.pivomod.registry;

import com.pivomod.Pivomod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.effect.HangoverEffect;
import com.pivomod.effect.IntoxicationEffect;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    public static final net.minecraft.core.Holder<MobEffect> INTOXICATION = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Pivomod.id("intoxication"), new IntoxicationEffect());
    public static final net.minecraft.core.Holder<MobEffect> HANGOVER = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Pivomod.id("hangover"), new HangoverEffect());

    private ModEffects() {
    }
}
