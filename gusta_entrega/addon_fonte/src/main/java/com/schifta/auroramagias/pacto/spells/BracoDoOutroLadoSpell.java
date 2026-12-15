package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.Tarefas;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Braço do Outro Lado: braços de sombra brotam do chão em linha reta e ferem todos no caminho. */
public class BracoDoOutroLadoSpell extends PactoSpell {
    static final DustParticleOptions SOMBRA = new DustParticleOptions(new Vector3f(0.06f, 0.03f, 0.10f), 1.6f);
    static final DustParticleOptions SOMBRA_AZUL = new DustParticleOptions(new Vector3f(0.20f, 0.45f, 1.0f), 1.0f);
    public static final int ALCANCE = 10;

    public BracoDoOutroLadoSpell() {
        super("braco_do_outro_lado", 9, 60, 5, 28, 7);
    }

    @Override
    protected ModConfigSpec.IntValue divida() {
        return PactoConfig.DIVIDA_BRACO;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.WARDEN_DIG);
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.TOUCH_GROUND_ANIMATION;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            float dano = getSpellPower(spellLevel, caster);
            Vec3 dir = new Vec3(caster.getLookAngle().x, 0, caster.getLookAngle().z);
            if (dir.lengthSqr() < 1e-4) dir = caster.getForward();
            Vec3 d = dir.normalize();
            Vec3 inicio = caster.position();
            Set<UUID> atingidos = new HashSet<>();
            Tarefas.agendar(sl, ALCANCE * 2 + 14, t -> {
                // um braço novo a cada 2 ticks; cada braço fica ~14 ticks saindo e voltando
                for (int i = 0; i <= Math.min(ALCANCE, t / 2); i++) {
                    int idade = t - i * 2;
                    if (idade < 0 || idade > 14) continue;
                    Vec3 p = chao(sl, inicio.add(d.scale(1.5 + i)), caster.getY());
                    if (p == null) continue;
                    braco(sl, p, d, idade);
                    if (idade == 2) {
                        sl.playSound(null, p.x, p.y, p.z, SoundEvents.SCULK_SHRIEKER_BREAK, SoundSource.PLAYERS, 0.6f, 0.6f);
                        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.3, 2.0, 1.3))) {
                            if (e == caster || !atingidos.add(e.getUUID())) continue;
                            if (DamageSources.applyDamage(e, dano, getDamageSource(caster))) {
                                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.45, 0));
                                e.hurtMarked = true;
                            }
                        }
                    }
                }
                return true;
            });
            somaDivida(caster);
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    /** Acha o chão perto da altura do Gusta (sobe e desce até 3 blocos). */
    static Vec3 chao(ServerLevel sl, Vec3 p, double yRef) {
        Vec3 cima = new Vec3(p.x, yRef + 3, p.z), baixo = new Vec3(p.x, yRef - 4, p.z);
        HitResult h = sl.clip(new ClipContext(cima, baixo, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        if (h.getType() == HitResult.Type.MISS) return null;
        return h.getLocation();
    }

    /** Um braço de sombra saindo do chão: sobe, abre os dedos, afunda. */
    static void braco(ServerLevel sl, Vec3 base, Vec3 dir, int idade) {
        double sobe = idade < 6 ? idade / 6.0 : idade < 10 ? 1.0 : Math.max(0, (14 - idade) / 4.0);
        double h = 2.2 * sobe;
        Vec3 lado = new Vec3(-dir.z, 0, dir.x);
        for (double y = 0; y < h; y += 0.22) {
            double curva = Math.sin(y * 0.9) * 0.15;
            sl.sendParticles(SOMBRA, base.x + lado.x * curva, base.y + y, base.z + lado.z * curva, 1, 0.05, 0.02, 0.05, 0);
        }
        if (sobe > 0.6) {
            Vec3 mao = base.add(0, h, 0);
            for (int dedo = -2; dedo <= 2; dedo++) {
                for (int k = 1; k <= 3; k++) {
                    Vec3 q = mao.add(lado.scale(dedo * 0.13 * (1 + k * 0.4))).add(dir.scale(k * 0.12)).add(0, k * 0.12 - Math.abs(dedo) * 0.04 * k, 0);
                    sl.sendParticles(SOMBRA, q.x, q.y, q.z, 1, 0.01, 0.01, 0.01, 0);
                }
            }
            sl.sendParticles(SOMBRA_AZUL, mao.x, mao.y, mao.z, 2, 0.15, 0.1, 0.15, 0);
        }
        if (idade < 3) {
            sl.sendParticles(ParticleTypes.SCULK_SOUL, base.x, base.y + 0.1, base.z, 2, 0.3, 0.05, 0.3, 0.02);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, base.x, base.y + 0.1, base.z, 2, 0.3, 0.05, 0.3, 0.01);
        }
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.damage", fmt(getSpellPower(spellLevel, caster))),
                Component.translatable("ui.irons_spellbooks.distance", ALCANCE));
    }
}
