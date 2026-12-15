package com.schifta.auroramagias.pacto.spells;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.gusta.Divida;
import com.schifta.auroramagias.pacto.PactoDamage;
import com.schifta.auroramagias.pacto.Tarefas;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Abertura do Véu (suprema): só com a Dívida cheia. Abre uma fenda no chão; braços de sombra puxam os inimigos
 * para o centro por 3 s e no fim a fenda explode. Depois o livro cobra (zera a Dívida e tira um pouco de vida).
 */
public class AberturaDoVeuSpell extends PactoSpell {
    public static final int DURACAO = 60;
    public static final float RAIO = 8f;

    public AberturaDoVeuSpell() {
        super("abertura_do_veu", 60, 50, 0, 20, 5);
    }

    public static float danoPulso(int nivel) {
        return 6 + 2 * nivel;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.WARDEN_SONIC_CHARGE);
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.CAST_T_POSE;
    }

    @Override
    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData data) {
        if (entity instanceof Player p && !Divida.cheia(p)) {
            if (p instanceof ServerPlayer sp) {
                sp.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("ui.aurora_magias.abertura_sem_divida").withStyle(ChatFormatting.RED)));
            }
            return false;
        }
        return true;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            Vec3 c = Utils.getTargetBlock(level, caster, ClipContext.Fluid.NONE, 20).getLocation();
            float pulso = danoPulso(spellLevel);
            float fim = getSpellPower(spellLevel, caster);
            sl.playSound(null, c.x, c.y, c.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.8f, 0.6f);
            Tarefas.agendar(sl, DURACAO + 1, t -> {
                double abre = Math.min(1.0, t / 10.0);
                // fenda: anel e risco central
                if (t % 2 == 0) {
                    for (int k = 0; k < 24; k++) {
                        double a = k * Math.PI / 12 + t * 0.05;
                        double r = RAIO * abre * (0.85 + 0.15 * Math.sin(k * 3 + t * 0.3));
                        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x + Math.cos(a) * r, c.y + 0.1, c.z + Math.sin(a) * r, 1, 0, 0.02, 0, 0);
                    }
                    sl.sendParticles(ParticleTypes.SCULK_SOUL, c.x, c.y + 0.2, c.z, 6, 0.6 * abre, 0.1, 0.6 * abre, 0.03);
                    sl.sendParticles(ParticleTypes.REVERSE_PORTAL, c.x, c.y + 0.3, c.z, 10, 1.2 * abre, 0.2, 1.2 * abre, 0.05);
                }
                // braços em volta da fenda
                for (int b = 0; b < 6; b++) {
                    int idade = (t + b * 5) % 15;
                    double a = b * Math.PI / 3 + t * 0.02;
                    Vec3 base = BracoDoOutroLadoSpell.chao(sl, c.add(Math.cos(a) * RAIO * 0.55, 0, Math.sin(a) * RAIO * 0.55), c.y);
                    if (base != null) BracoDoOutroLadoSpell.braco(sl, base, c.subtract(base).normalize(), idade);
                }
                // puxa e fere
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(RAIO, 4, RAIO))) {
                    if (e == caster || e.isAlliedTo(caster) || e.distanceToSqr(c) > RAIO * RAIO) continue;
                    Vec3 puxa = c.subtract(e.position()).normalize().scale(0.12);
                    e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(puxa.x, 0.02, puxa.z));
                    e.hurtMarked = true;
                    if (t % 10 == 0 && t > 0) DamageSources.applyDamage(e, pulso, getDamageSource(caster));
                }
                if (t == DURACAO) {
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(RAIO * 0.6, 3, RAIO * 0.6))) {
                        if (e == caster || e.isAlliedTo(caster)) continue;
                        e.invulnerableTime = 0;
                        DamageSources.applyDamage(e, fim, getDamageSource(caster));
                        e.setDeltaMovement(e.position().subtract(c).normalize().scale(0.8).add(0, 0.6, 0));
                        e.hurtMarked = true;
                    }
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y + 0.5, c.z, 120, RAIO * 0.3, 0.6, RAIO * 0.3, 0.2);
                    sl.sendParticles(ParticleTypes.SONIC_BOOM, c.x, c.y + 1, c.z, 1, 0, 0, 0, 0);
                    sl.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.4f, 0.7f);
                }
                return true;
            });
            // o livro cobra a abertura: zera a Dívida e tira um pouco de vida (nunca mata)
            if (caster instanceof Player p) {
                Divida.zerar(p);
                float custo = Math.min(p.getMaxHealth() * PactoConfig.DIVIDA_ABERTURA_COBRA_VIDA.get().floatValue(), p.getHealth() - 1);
                if (custo > 0) {
                    p.invulnerableTime = 0;
                    p.hurt(PactoDamage.de(sl, null, null), custo);
                }
            }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }

    @Override
    protected List<MutableComponent> info(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.aurora_magias.abertura_pulso", fmt(danoPulso(spellLevel))),
                Component.translatable("ui.aurora_magias.abertura_fim", fmt(getSpellPower(spellLevel, caster))),
                Component.translatable("ui.irons_spellbooks.radius", fmt(RAIO)),
                Component.translatable("ui.aurora_magias.abertura_requer").withStyle(ChatFormatting.DARK_RED));
    }
}
