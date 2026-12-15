package com.schifta.auroramagias.gusta;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Selos do Escudo Rúnico: cada selo bloqueia um ataque inteiro. Guardados só na memória do servidor. */
public final class Selos {
    private Selos() {
    }

    private static final class Estado {
        LivingEntity dono;
        int selos;
        long ate;
    }

    private static final Map<UUID, Estado> SELOS = new HashMap<>();

    public static void dar(LivingEntity alvo, int quantos, int duracaoTicks) {
        Estado e = SELOS.computeIfAbsent(alvo.getUUID(), k -> new Estado());
        e.dono = alvo;
        e.selos = Math.max(e.selos, quantos);
        e.ate = alvo.level().getGameTime() + duracaoTicks;
    }

    public static int quantos(LivingEntity alvo) {
        Estado e = SELOS.get(alvo.getUUID());
        return e == null ? 0 : e.selos;
    }

    /** Gasta um selo; true se o ataque foi bloqueado. */
    public static boolean consumir(LivingEntity alvo) {
        Estado e = SELOS.get(alvo.getUUID());
        if (e == null || e.selos <= 0) return false;
        e.selos--;
        if (alvo.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ENCHANT, alvo.getX(), alvo.getY() + alvo.getBbHeight() / 2, alvo.getZ(), 30, 0.5, 0.6, 0.5, 0.4);
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, alvo.getX(), alvo.getY() + alvo.getBbHeight() / 2, alvo.getZ(), 12, 0.4, 0.5, 0.4, 0.05);
            sl.playSound(null, alvo.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 1.2f, 0.7f);
        }
        if (e.selos <= 0) SELOS.remove(alvo.getUUID());
        return true;
    }

    /** Desenha os selos girando e apaga os vencidos. Chamado a cada tick do servidor. */
    public static void tick(long tickServidor) {
        Iterator<Map.Entry<UUID, Estado>> it = SELOS.entrySet().iterator();
        while (it.hasNext()) {
            Estado e = it.next().getValue();
            LivingEntity a = e.dono;
            if (a == null || !a.isAlive() || a.isRemoved() || a.level().getGameTime() > e.ate) {
                it.remove();
                continue;
            }
            if (tickServidor % 2 != 0 || !(a.level() instanceof ServerLevel sl)) continue;
            double r = a.getBbWidth() * 0.6 + 0.7;
            double y = a.getY() + a.getBbHeight() * 0.55;
            for (int i = 0; i < e.selos; i++) {
                double ang = tickServidor * 0.12 + i * (Math.PI * 2 / e.selos);
                double x = a.getX() + Math.cos(ang) * r, z = a.getZ() + Math.sin(ang) * r;
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1, 0.02, 0.02, 0.02, 0);
                sl.sendParticles(ParticleTypes.ENCHANT, x, y + 0.15, z, 2, 0.1, 0.1, 0.1, 0);
            }
        }
    }

    public static void limpar() {
        SELOS.clear();
    }
}
