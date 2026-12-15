package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.gusta.Selos;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/** Escudo Rúnico: 3 a 5 selos giram em volta do Gusta (ou do aliado que ele mira) e bloqueiam os próximos ataques. */
public class EscudoRunicoSpell extends PactoSpell {
    public static final int DURACAO = 20 * 30;

    public EscudoRunicoSpell() {
        super("escudo_runico", 20, 50, 5, 1, 0);
    }

    public static int selos(int nivel) {
        return 3 + (nivel - 1) / 2; // 3, 3, 4, 4, 5
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.AMETHYST_BLOCK_RESONATE);
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.SELF_CAST_ANIMATION;
    }

    @Override
    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData data) {
        // mira num aliado; se não tiver ninguém, o escudo vai no próprio Gusta
        if (!Utils.preCastTargetHelper(level, entity, data, this, 16, 0.25f, false,
                e -> e instanceof Player || e.isAlliedTo(entity) || (e instanceof OwnableEntity o && entity.equals(o.getOwner())))) {
            data.resetAdditionalCastData();
        }
        return true;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            LivingEntity alvo = caster;
            if (data.getAdditionalCastData() instanceof TargetEntityCastData t && t.getTarget(sl) != null) alvo = t.getTarget(sl);
            Selos.dar(alvo, selos(spellLevel), DURACAO);
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.aurora_magias.selos", selos(spellLevel)),
                Component.translatable("ui.aurora_magias.duracao", DURACAO / 20));
    }
}
