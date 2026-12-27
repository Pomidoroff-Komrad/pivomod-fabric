package com.pivomod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * "Hangover" — the morning after. While it lasts, keeps Slowness I and Weakness I applied.
 * Can be cured with milk, like any other effect.
 */
public class HangoverEffect extends MobEffect {
    public HangoverEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A6A4F);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, false, false));
        return true;
    }
}
