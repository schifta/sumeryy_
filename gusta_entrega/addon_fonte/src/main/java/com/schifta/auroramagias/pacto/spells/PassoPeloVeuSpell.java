package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.PactoRegistry;
import com.schifta.auroramagias.pacto.Tarefas;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.spells.ender.TeleportSpell;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.Optional;

/** Passo pelo Véu: teleporte curto num rastro de fumaça azul; deixa fogo espiritual onde ele estava. */
public class PassoPeloVeuSpell extends PactoSpell {
    public PassoPeloVeuSpell() {
        super("passo_pelo_veu", 8, 30, 3, 2, 1);
    }

    public static float distancia(int nivel) {
        return 6 + nivel;
    }

    @Override
    protected ModConfigSpec.IntValue divida() {
        return PactoConfig.DIVIDA_PASSO;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.SOUL_ESCAPE.value());
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            Vec3 origem = caster.position();
            Vec3 destino = TeleportSpell.findTeleportLocation(level, caster, distancia(spellLevel));
            if (caster.isPassenger()) caster.stopRiding();
            rastro(sl, origem, destino);
            Utils.handleSpellTeleport(this, caster, destino);
            caster.resetFallDistance();
            float dps = getSpellPower(spellLevel, caster);
            int nivel = spellLevel;
            // poça de fogo espiritual onde ele estava (3 s)
            Tarefas.agendar(sl, 60, t -> {
                if (t % 4 == 0) sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, origem.x, origem.y + 0.1, origem.z, 8, 0.9, 0.05, 0.9, 0.01);
                if (t % 10 == 0) {
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(origem, origem).inflate(1.6, 1.0, 1.6))) {
                        if (e == caster) continue;
                        if (DamageSources.applyDamage(e, dps / 2, getDamageSource(caster))) {
                            e.addEffect(new MobEffectInstance(PactoRegistry.FOGO_ESPIRITUAL, 40, Math.max(0, nivel - 1)), caster);
                        }
                    }
                }
                return true;
            });
            somaDivida(caster);
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    private static void rastro(ServerLevel sl, Vec3 a, Vec3 b) {
        Vec3 d = b.subtract(a);
        int n = (int) Math.max(4, d.length() * 3);
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.add(d.scale(i / (double) n)).add(0, 1, 0);
            sl.sendParticles(ParticleTypes.SOUL, p.x, p.y, p.z, 1, 0.15, 0.3, 0.15, 0.01);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 1, 0.1, 0.2, 0.1, 0.0);
        }
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, a.x, a.y + 1, a.z, 25, 0.3, 0.6, 0.3, 0.04);
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.x, b.y + 1, b.z, 25, 0.3, 0.6, 0.3, 0.04);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.distance", fmt(distancia(spellLevel))),
                Component.translatable("ui.aurora_magias.poca_fogo", fmt(getSpellPower(spellLevel, caster))));
    }
}
