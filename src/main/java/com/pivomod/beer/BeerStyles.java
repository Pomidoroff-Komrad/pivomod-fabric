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
 * Built-in registry of beer styles and the style matching rules (README.md).
 */
public final class BeerStyles {
    public static final ResourceLocation PALE_ALE_ID = Pivomod.id("pale_ale");
    public static final ResourceLocation PALE_LAGER_ID = Pivomod.id("pale_lager");
    public static final ResourceLocation IPA_ID = Pivomod.id("ipa");
    public static final ResourceLocation STOUT_ID = Pivomod.id("stout");
    public static final ResourceLocation ORANGE_BEER_ID = Pivomod.id("orange_beer");
    public static final ResourceLocation RADLER_ID = Pivomod.id("radler");
    public static final ResourceLocation HOMEBREW_ID = Pivomod.id("homebrew");
    public static final ResourceLocation SPOILED_ID = Pivomod.id("spoiled");

    /** Ingredient ids used in grain bills. */
    public static final ResourceLocation GRAIN_PALE_MALT = Pivomod.id("malt");
    public static final ResourceLocation GRAIN_DARK_MALT = Pivomod.id("dark_malt");
    public static final ResourceLocation GRAIN_ROASTED_MALT = Pivomod.id("roasted_malt");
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

    /** Premium hoppy ale: 3 hop cones and 6% ABV buy speed and a mining boost. */
    public static final BeerStyle IPA = register(new BeerStyle(
            IPA_ID, 6.0F, 55, 8, 0xBF6E28, 4, 3.0F,
            List.of(
                    new BeerStyle.BonusEffect(MobEffects.MOVEMENT_SPEED, 600, 0),
                    new BeerStyle.BonusEffect(MobEffects.DIG_SPEED, 500, 0)
            )));

    /** Hearty dark ale: roasted malt buys damage resistance and a long meal. */
    public static final BeerStyle STOUT = register(new BeerStyle(
            STOUT_ID, 4.8F, 38, 34, 0x2E211B, 4, 3.0F,
            List.of(
                    new BeerStyle.BonusEffect(MobEffects.DAMAGE_RESISTANCE, 600, 0),
                    new BeerStyle.BonusEffect(MobEffects.SATURATION, 200, 0)
            )));

    /** Refreshing citrus beer: orange juice adds regeneration on top of the pale ale base. */
    public static final BeerStyle ORANGE_BEER = register(new BeerStyle(
            ORANGE_BEER_ID, 4.8F, 24, 7, 0xE8882B, 4, 3.0F,
            List.of(
                    new BeerStyle.BonusEffect(MobEffects.MOVEMENT_SPEED, 400, 0),
                    new BeerStyle.BonusEffect(MobEffects.REGENERATION, 200, 0),
                    new BeerStyle.BonusEffect(MobEffects.SATURATION, 120, 0)
            )));

    /** Session drink: one pale ale + one juice become two light bottles (2 x 0.51 dose). */
    public static final BeerStyle RADLER = register(new BeerStyle(
            RADLER_ID, 2.3F, 16, 6, 0xEDCE7E, 2, 1.8F,
            List.of(
                    new BeerStyle.BonusEffect(MobEffects.MOVEMENT_SPEED, 240, 0),
                    new BeerStyle.BonusEffect(MobEffects.SATURATION, 80, 0)
            )));

    public static final BeerStyle HOMEBREW = register(new BeerStyle(
            HOMEBREW_ID, 3.2F, 12, 5, 0xB4883C, 2, 1.2F, List.of()));

    public static final BeerStyle SPOILED = register(new BeerStyle(
            SPOILED_ID, 2.0F, 8, 8, 0x8A7A3A, 1, 0.5F,
            List.of(
                    new BeerStyle.BonusEffect(MobEffects.CONFUSION, 300, 0),
                    new BeerStyle.BonusEffect(MobEffects.HUNGER, 600, 0),
                    new BeerStyle.BonusEffect(MobEffects.POISON, 200, 0),
                    new BeerStyle.BonusEffect(MobEffects.WEAKNESS, 600, 0),
                    new BeerStyle.BonusEffect(MobEffects.MOVEMENT_SLOWDOWN, 400, 0)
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
        return resolve(wort, spoiled, false, false);
    }

    public static BeerStyle resolve(HoppedWortData wort, boolean spoiled, boolean bottomFermentation) {
        return resolve(wort, spoiled, bottomFermentation, false);
    }

    public static BeerStyle resolve(HoppedWortData wort, boolean spoiled, boolean bottomFermentation,
                                    boolean orangeJuice) {
        if (spoiled) {
            return SPOILED;
        }
        boolean paleMaltOnly = onlyGrain(wort, GRAIN_PALE_MALT);
        boolean roastedMaltOnly = onlyGrain(wort, GRAIN_ROASTED_MALT);
        int earlyHops = wort.totalEarlyHops();
        int lateHops = wort.totalLateHops();
        if (paleMaltOnly && earlyHops >= 1 && lateHops >= 1) {
            // Orange Beer is the 2-hop recipe (one bittering + one aroma cone). With a third
            // bittering hop the wort becomes IPA or lager instead and the juice is not used up.
            if (orangeJuice && earlyHops == 1 && lateHops == 1) {
                return ORANGE_BEER;
            }
            if (!bottomFermentation && earlyHops >= 2) {
                return IPA;
            }
            return bottomFermentation ? PALE_LAGER : PALE_ALE;
        }
        if (roastedMaltOnly && earlyHops >= 1 && lateHops >= 1 && !bottomFermentation) {
            return STOUT;
        }
        return HOMEBREW;
    }

    private static boolean onlyGrain(HoppedWortData wort, ResourceLocation grain) {
        return wort.grains().size() == 1 && wort.grains().getOrDefault(grain, 0) == 1;
    }
}
