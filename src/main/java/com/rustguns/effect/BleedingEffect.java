package com.rustguns.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.server.world.ServerWorld;

/** Кровотечение, как в Rust: раз в 1.5 сек урон мимо брони. */
public class BleedingEffect extends StatusEffect {
    public BleedingEffect() { super(StatusEffectCategory.HARMFUL, 0x9B1C1C); }

    @Override public boolean canApplyUpdateEffect(int duration, int amplifier) { return duration % 30 == 0; }

    @Override
    public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
        entity.damage(world, world.getDamageSources().magic(), 1.0f + amplifier);
        return true;
    }
}
