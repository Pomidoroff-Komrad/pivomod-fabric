package com.pivomod.drink;

import com.pivomod.registry.ModAttachments;
import com.pivomod.registry.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Server-side tick of the alcohol state: decay, intoxication effect upkeep,
 * level-up messages and the hangover trigger.
 */
public final class AlcoholEvents {
    private AlcoholEvents() {
    }

    public static void onPlayerTick(ServerPlayer player) {
        AlcoholState state = player.getAttachedOrCreate(ModAttachments.ALCOHOL);
        if (state.dose <= 0.0 && state.peakDose <= 0.0 && state.lastLevel == -1) {
            return;
        }

        if (state.dose > 0.0) {
            state.dose = Math.max(0.0, state.dose - DrinkMath.DECAY_PER_TICK);
            state.peakDose = Math.max(state.peakDose, state.dose);
        }

        int level = DrinkMath.levelFor(state.dose);
        int remaining = Math.max(20, DrinkMath.remainingTicks(state.dose));

        if (level >= 0) {
            MobEffectInstance current = player.getEffect(ModEffects.INTOXICATION);
            if (level != state.lastLevel) {
                player.removeEffect(ModEffects.INTOXICATION);
                player.addEffect(new MobEffectInstance(ModEffects.INTOXICATION, remaining, level, false, true, true));
                player.displayClientMessage(Component.translatable("message.pivomod.tipsy." + level), true);
                state.lastLevel = level;
            } else if (current == null || current.getAmplifier() != level) {
                if (current != null) {
                    player.removeEffect(ModEffects.INTOXICATION);
                }
                player.addEffect(new MobEffectInstance(ModEffects.INTOXICATION, remaining, level, false, true, true));
            } else if (remaining > current.getDuration()) {
                // Drank more at the same level: extend the effect to the new time-to-sober.
                player.addEffect(new MobEffectInstance(ModEffects.INTOXICATION, remaining, level, false, true, true));
            }
        } else if (state.lastLevel >= 0) {
            // Just sobered up.
            player.removeEffect(ModEffects.INTOXICATION);
            player.displayClientMessage(Component.translatable("message.pivomod.sober"), true);
            state.lastLevel = -1;
            if (state.peakDose >= DrinkMath.HANGOVER_THRESHOLD) {
                int duration = DrinkMath.hangoverDuration(state.peakDose);
                player.addEffect(new MobEffectInstance(ModEffects.HANGOVER, duration, 0, false, true, true));
                player.displayClientMessage(Component.translatable("message.pivomod.hangover"), true);
            }
            state.peakDose = 0.0;
        }
    }
}
