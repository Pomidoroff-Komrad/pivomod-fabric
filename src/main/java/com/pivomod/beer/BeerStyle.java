package com.pivomod.beer;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

import java.util.List;

/**
 * A beer style: statistics, colour, food values and bonus effects for a full 500 ml serving.
 * Intoxication itself is not listed here: it is driven by alcohol doses (see README.md).
 */
public record BeerStyle(
        ResourceLocation id,
        float abv,
        int ibu,
        int srm,
        int color,
        int nutrition,
        float saturation,
        List<BonusEffect> bonusEffects
) {
    public String translationKey() {
        return "beer_style." + id.getNamespace() + "." + id.getPath();
    }

    public Component displayName() {
        return Component.translatable(translationKey());
    }

    public ResourceLocation modelId() {
        return id;
    }

    /** A bonus effect of the style; base duration is for a full 500 ml bottle. */
    public record BonusEffect(Holder<MobEffect> effect, int durationTicks, int amplifier) {
    }
}
