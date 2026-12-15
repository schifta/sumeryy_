package com.schifta.auroramagias.pacto;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marca da Cobrança: só um marcador; quem cobra fica guardado em {@link com.schifta.auroramagias.gusta.Cobrancas}. */
public class MarcaEffect extends MobEffect {
    public MarcaEffect() {
        super(MobEffectCategory.HARMFUL, 0x9B1C2E);
    }
}
