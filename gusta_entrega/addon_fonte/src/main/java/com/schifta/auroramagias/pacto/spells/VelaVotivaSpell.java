package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.entity.VelaVotivaProjectile;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.Optional;

/** Vela Votiva: arremessa uma das velas que voam em volta dele; ela explode em fogo azul. */
public class VelaVotivaSpell extends PactoSpell {
    public VelaVotivaSpell() {
        super("vela_votiva", 6, 25, 5, 10, 3);
    }

    public static float raio(int nivel) {
        return 2.5f + 0.25f * nivel;
    }

    @Override
    protected ModConfigSpec.IntValue divida() {
        return PactoConfig.DIVIDA_VELA;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.FIRECHARGE_USE);
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.THROW_SINGLE_ITEM;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (!level.isClientSide) {
            level.addFreshEntity(VelaVotivaProjectile.criar(level, caster, getSpellPower(spellLevel, caster), raio(spellLevel), spellLevel));
            somaDivida(caster);
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.damage", fmt(getSpellPower(spellLevel, caster))),
                Component.translatable("ui.irons_spellbooks.radius", fmt(raio(spellLevel))));
    }
}
