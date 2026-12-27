package com.pivomod.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * "Intoxication" — the alcoholic haze. The amplifier equals the intoxication level 0..4
 * (see README.md). Levels 0-1 are harmless; 2+ cause periodic nausea, 3+ slowness,
 * 4+ weakness, and a drunkard's burp.
 */
public class IntoxicationEffect extends MobEffect {
    public IntoxicationEffect() {
        super(MobEffectCategory.NEUTRAL, 0xD9A441);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel level) {
            RandomSource random = level.random;
            if (amplifier == 2) {
                if (random.nextFloat() < 0.25F) {
                    addNausea(entity);
                }
            } else if (amplifier == 3) {
                if (random.nextFloat() < 0.35F) {
                    addNausea(entity);
                }
                entity.addEffect(hidden(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
            } else if (amplifier >= 4) {
                if (random.nextFloat() < 0.40F) {
                    entity.addEffect(hidden(MobEffects.CONFUSION, 80, 0));
                }
                entity.addEffect(hidden(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                entity.addEffect(hidden(MobEffects.WEAKNESS, 60, 0));
            }

            float burpChance = amplifier >= 4 ? 0.2F : (amplifier >= 2 ? 0.125F : 0.0F);
            if (burpChance > 0.0F && random.nextFloat() < burpChance) {
                level.playSound(null, entity.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS,
                        0.4F, 0.8F + random.nextFloat() * 0.2F);
            }
        }
        return true;
    }

    private static void addNausea(LivingEntity entity) {
        entity.addEffect(hidden(MobEffects.CONFUSION, 60, 0));
    }

    private static MobEffectInstance hidden(net.minecraft.core.Holder<MobEffect> effect, int duration, int amplifier) {
        return new MobEffectInstance(effect, duration, amplifier, false, false, false);
    }
}
