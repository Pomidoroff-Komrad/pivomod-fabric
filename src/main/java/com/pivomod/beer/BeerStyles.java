package com.pivomod.beer;

import com.pivomod.Pivomod;
import com.pivomod.component.HoppedWortData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Built-in registry of beer styles for v0.1 and the style matching rules
 * (README.md).
 */
public final class BeerStyles {
    public static final ResourceLocation PALE_ALE_ID = Pivomod.id("pale_ale");
    public static final ResourceLocation PALE_LAGER_ID = Pivomod.id("pale_lager");
    public static final ResourceLocation HOMEBREW_ID = Pivomod.id("homebrew");
    public static final ResourceLocation SPOILED_ID = Pivomod.id("spoiled");

    /** Ingredient id used in grain bills for pale malt. */
    public static final ResourceLocation GRAIN_PALE_MALT = Pivomod.id("malt");
    /** Ingredient id used in hop additions for hops. */
    public static final ResourceLocation HOP_HOPS = Pivomod.id("hops");

    private static final Map<ResourceLocation, BeerStyle> REGISTRY = new LinkedHashMap<>();

    public static final BeerStyle PALE_ALE = register(new BeerStyle(
            PALE_ALE_ID, 4.5F, 32, 6, 0xD9A441, 3, 2.4F,
            List.of(
                    new BeerStyle.BonusEffect(MobEffects.MOVEMENT_SPEED, 400, 0),
                    new BeerStyle.BonusEffect(MobEffects.SATURATION, 120, 0)
            )));

    public static final BeerStyle PALE_LAGER = register(new BeerStyle(
            PALE_LAGER_ID, 4.5F, 32, 4, 0xE7BB55, 3, 2.4F, PALE_ALE.bonusEffects()));

    public static final BeerStyle HOMEBREW = register(new BeerStyle(
            HOMEBREW_ID, 3.2F, 12, 5, 0xC9973F, 2, 1.2F, List.of()));

    public static final BeerStyle SPOILED = register(new BeerStyle(
            SPOILED_ID, 2.0F, 8, 8, 0x8A7A3A, 1, 0.5F,
            List.of(
                    new BeerStyle.BonusEffect(MobEffects.CONFUSION, 300, 0),
                    new BeerStyle.BonusEffect(MobEffects.HUNGER, 600, 0)
            )));

    private BeerStyles() {
    }

    private static BeerStyle register(BeerStyle style) {
        REGISTRY.put(style.id(), style);
        return style;
    }

    public static BeerStyle get(ResourceLocation id) {
        return REGISTRY.getOrDefault(id, HOMEBREW);
    }

    public static Map<ResourceLocation, BeerStyle> all() {
        return Collections.unmodifiableMap(REGISTRY);
    }

    /** Display name of a beer, including its spice when one was added in the kettle. */
    public static Component displayName(ResourceLocation styleId, @Nullable ResourceLocation spiceId) {
        BeerStyle style = get(styleId);
        if (spiceId == null || style == SPOILED || BeerSpices.get(spiceId) == null) {
            return style.displayName();
        }
        return Component.translatable("beer_style." + styleId.getNamespace() + "." + styleId.getPath()
                + ".with." + spiceId.getPath());
    }

    /** RGB colour of a beer, tinted by its spice when one was added in the kettle. */
    public static int color(ResourceLocation styleId, @Nullable ResourceLocation spiceId) {
        BeerStyle style = get(styleId);
        if (spiceId == null || style == SPOILED) {
            return style.color();
        }
        return BeerSpices.tint(style.color(), spiceId);
    }

    /** SRM colour value of a beer, shifted by its spice; spoiled beer keeps its own value. */
    public static int srm(BeerStyle style, @Nullable ResourceLocation spiceId) {
        if (spiceId == null || style == SPOILED) {
            return style.srm();
        }
        return BeerSpices.srm(style.srm(), spiceId);
    }

    public static BeerStyle resolve(HoppedWortData wort, boolean spoiled) {
        return resolve(wort, spoiled, false);
    }

    public static BeerStyle resolve(HoppedWortData wort, boolean spoiled, boolean bottomFermentation) {
        if (spoiled) {
            return SPOILED;
        }
        boolean paleMaltOnly = wort.grains().size() == 1
                && wort.grains().getOrDefault(GRAIN_PALE_MALT, 0) == 1;
        if (paleMaltOnly && wort.totalEarlyHops() >= 1 && wort.totalLateHops() >= 1) {
            return bottomFermentation ? PALE_LAGER : PALE_ALE;
        }
        return HOMEBREW;
    }
}
