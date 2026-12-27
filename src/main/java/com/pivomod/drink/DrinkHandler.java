package com.pivomod.drink;

import com.pivomod.beer.BeerStyle;
import com.pivomod.registry.ModAttachments;
import com.pivomod.tutorial.TutorialEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

/** Applies a portion of beer to a player: food, bonus effects and alcohol dose. Server side. */
public final class DrinkHandler {
    private DrinkHandler() {
    }

    public static void consumePortion(ServerPlayer player, BeerStyle style, int volumeMl, boolean chug) {
        if (volumeMl <= 0) {
            return;
        }
        int nutrition = DrinkMath.scaledNutrition(style.nutrition(), volumeMl);
        float saturation = DrinkMath.scaledSaturation(style.saturation(), volumeMl);
        player.getFoodData().eat(nutrition, saturation);

        for (BeerStyle.BonusEffect bonus : style.bonusEffects()) {
            int duration = DrinkMath.scaledDuration(bonus.durationTicks(), volumeMl, chug);
            player.addEffect(new MobEffectInstance(bonus.effect(), duration, bonus.amplifier()));
        }

        double added = DrinkMath.dose(style.abv(), volumeMl, chug);
        AlcoholState state = player.getAttachedOrCreate(ModAttachments.ALCOHOL);
        state.dose = Math.min(DrinkMath.MAX_DOSE, state.dose + added);
        state.peakDose = Math.max(state.peakDose, state.dose);

        // The final step of the "First Brew" quest: the player has actually tasted the beer.
        TutorialEvents.onDrink(player);
    }
}
