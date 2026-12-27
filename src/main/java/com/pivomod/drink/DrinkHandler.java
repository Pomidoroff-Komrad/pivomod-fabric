package com.pivomod.drink;

import com.pivomod.beer.BeerStyle;
import com.pivomod.registry.ModAttachments;
import com.pivomod.tutorial.TutorialEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodData;

/** Applies a portion of beer to a player: food, bonus effects and alcohol dose. Server side. */
public final class DrinkHandler {
    private DrinkHandler() {
    }

    /**
     * @param volumeBeforeMl how much beer was in the container before this portion
     * @param amountMl       how much is drunk right now
     * @param chug           true for chugging the rest of the bottle (doubles the dose)
     */
    public static void consumePortion(ServerPlayer player, BeerStyle style, int volumeBeforeMl, int amountMl, boolean chug) {
        if (amountMl <= 0) {
            return;
        }
        int remainingMl = Math.max(0, volumeBeforeMl - amountMl);
        // Nutrition is cumulative-rounded so sips conserve the whole bottle; saturation is linear.
        // FoodData.eat() multiplies the saturation modifier by the nutrition passed in, which
        // would make a 0-food sip drop its saturation, so food and saturation are applied apart.
        int nutrition = DrinkMath.scaledNutrition(style.nutrition(), volumeBeforeMl, remainingMl);
        float saturation = Math.max(0.0F, DrinkMath.scaledSaturation(style.saturation(), amountMl));
        FoodData food = player.getFoodData();
        if (nutrition > 0) {
            food.eat(nutrition, 0.0F);
        }
        if (saturation > 0.0F) {
            float cap = food.getFoodLevel();
            food.setSaturation(Math.max(0.0F, Math.min(cap, food.getSaturationLevel() + saturation)));
        }

        for (BeerStyle.BonusEffect bonus : style.bonusEffects()) {
            int duration = DrinkMath.scaledDuration(bonus.durationTicks(), amountMl, chug);
            player.addEffect(new MobEffectInstance(bonus.effect(), duration, bonus.amplifier()));
        }

        double added = DrinkMath.dose(style.abv(), amountMl, chug);
        AlcoholState state = player.getAttachedOrCreate(ModAttachments.ALCOHOL);
        state.dose = Math.min(DrinkMath.MAX_DOSE, state.dose + added);
        state.peakDose = Math.max(state.peakDose, state.dose);

        // The final step of the "First Brew" quest: the player has actually tasted the beer.
        TutorialEvents.onDrink(player);
    }
}
