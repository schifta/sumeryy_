package com.schifta.auroramagias.pacto;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fogo espiritual (azul) da Chama das Almas e da Vela Votiva: dano mágico do Pacto uma vez por segundo.
 * Dano por segundo = 2 + 0,5 x amplificador (amplificador = nível do grimório - 1: 2 / 2,5 / 3 / 3,5 / 4).
 */
public class FogoEspiritualEffect extends MobEffect {
    public FogoEspiritualEffect() {
        super(MobEffectCategory.HARMFUL, PactoRegistry.COR);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel sl) {
            entity.invulnerableTime = 0;
            entity.hurt(PactoDamage.semDono(sl), 2.0f + 0.5f * amplifier);
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(),
                    6, entity.getBbWidth() * 0.4, entity.getBbHeight() * 0.3, entity.getBbWidth() * 0.4, 0.01);
        }
        return true;
    }
}
