package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.gusta.Cobrancas;
import com.schifta.auroramagias.pacto.PactoRegistry;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.Optional;

/** Cobrança: marca um inimigo; parte do dano que ele recebe, de qualquer um, volta como mana para o Gusta. */
public class CobrancaSpell extends PactoSpell {
    public CobrancaSpell() {
        super("cobranca", 18, 40, 5, 1, 0);
    }

    public static int duracao(int nivel) {
        return (6 + nivel) * 20;
    }

    public static float parte(int nivel) {
        return 0.40f + 0.05f * (nivel - 1);
    }

    @Override
    protected ModConfigSpec.IntValue divida() {
        return PactoConfig.DIVIDA_COBRANCA;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.EVOKER_PREPARE_WOLOLO);
    }

    @Override
    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData data) {
        return Utils.preCastTargetHelper(level, entity, data, this, 24, 0.35f);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl && data.getAdditionalCastData() instanceof TargetEntityCastData t) {
            LivingEntity alvo = t.getTarget(sl);
            if (alvo != null) {
                int dur = duracao(spellLevel);
                alvo.addEffect(new MobEffectInstance(PactoRegistry.MARCA_COBRANCA, dur, 0, false, true, true), caster);
                Cobrancas.marcar(alvo, caster, parte(spellLevel), dur);
                sl.sendParticles(ParticleTypes.SOUL, alvo.getX(), alvo.getY() + alvo.getBbHeight() + 0.3, alvo.getZ(), 15, 0.3, 0.2, 0.3, 0.02);
                somaDivida(caster);
            }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.aurora_magias.cobranca_parte", Math.round(parte(spellLevel) * 100)),
                Component.translatable("ui.aurora_magias.duracao", duracao(spellLevel) / 20));
    }
}
