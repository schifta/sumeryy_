package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.Tarefas;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;

/** Correntes do Pacto: correntes saem do chão debaixo do alvo e o prendem (lentidão extrema). */
public class CorrentesDoPactoSpell extends PactoSpell {
    private static final DustParticleOptions FERRO = new DustParticleOptions(new Vector3f(0.32f, 0.30f, 0.36f), 1.2f);

    public CorrentesDoPactoSpell() {
        super("correntes_do_pacto", 12, 35, 5, 3, 1);
    }

    public static int prisaoTicks(int nivel) {
        return Math.round(30 + 7.5f * (nivel - 1)); // 1,5 s -> 3 s
    }

    @Override
    protected ModConfigSpec.IntValue divida() {
        return PactoConfig.DIVIDA_CORRENTES;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.CHAIN_PLACE);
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
                int dur = prisaoTicks(spellLevel);
                DamageSources.applyDamage(alvo, getSpellPower(spellLevel, caster), getDamageSource(caster));
                alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, dur, 9, false, false, true), caster);
                alvo.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 128, false, false, false), caster); // salto 128 = não pula
                alvo.setDeltaMovement(Vec3.ZERO);
                alvo.hurtMarked = true;
                sl.playSound(null, alvo.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 1.4f, 0.6f);
                Tarefas.agendar(sl, dur, tk -> {
                    if (!alvo.isAlive()) return false;
                    if (tk % 3 == 0) correntes(sl, alvo, tk);
                    return true;
                });
                somaDivida(caster);
            }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    /** 4 correntes subindo do chão em espiral até o peito do alvo. */
    private static void correntes(ServerLevel sl, LivingEntity alvo, int tk) {
        double r = alvo.getBbWidth() * 0.75 + 0.3;
        double h = alvo.getBbHeight() * 0.8;
        for (int c = 0; c < 4; c++) {
            for (int i = 0; i < 6; i++) {
                double f = i / 5.0;
                double a = c * Math.PI / 2 + f * 1.6 + tk * 0.02;
                double rr = r * (1.0 - f * 0.45);
                sl.sendParticles(FERRO, alvo.getX() + Math.cos(a) * rr, alvo.getY() + f * h, alvo.getZ() + Math.sin(a) * rr, 1, 0, 0, 0, 0);
            }
        }
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, alvo.getX(), alvo.getY() + 0.05, alvo.getZ(), 3, r * 0.6, 0.02, r * 0.6, 0.0);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", fmt(getSpellPower(spellLevel, caster))),
                Component.translatable("ui.aurora_magias.prende", fmt(prisaoTicks(spellLevel) / 20.0)));
    }
}
