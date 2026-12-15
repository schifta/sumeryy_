package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.Optional;

/** Olho do Véu: o olho da capa se arregala e mostra o contorno de todos os inimigos em volta, até os invisíveis. */
public class OlhoDoVeuSpell extends PactoSpell {
    public OlhoDoVeuSpell() {
        super("olho_do_veu", 25, 40, 5, 1, 0);
    }

    public static int raio(int nivel) {
        return 16 + 4 * nivel;
    }

    public static int duracao(int nivel) {
        return (4 + nivel) * 20;
    }

    @Override
    protected ModConfigSpec.IntValue divida() {
        return PactoConfig.DIVIDA_OLHO;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.ENDER_EYE_DEATH);
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.SELF_CAST_ANIMATION;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            int r = raio(spellLevel);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(r))) {
                if (e == caster || e.isAlliedTo(caster) || (e instanceof OwnableEntity o && caster.equals(o.getOwner()))) continue;
                if (e instanceof Player p && (p.isSpectator() || p.isCreative())) continue;
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, duracao(spellLevel), 0, false, false, false), caster);
            }
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, caster.getX(), caster.getEyeY(), caster.getZ(), 40, 1.5, 0.2, 1.5, 0.2);
            somaDivida(caster);
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.radius", raio(spellLevel)),
                Component.translatable("ui.aurora_magias.duracao", duracao(spellLevel) / 20));
    }
}
