package com.schifta.auroramagias.gusta;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.network.SyncManaPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Cobrança: parte do dano que o alvo marcado recebe (de qualquer pessoa) vira mana para quem marcou. */
public final class Cobrancas {
    private Cobrancas() {
    }

    private record Marca(UUID dono, float parte, long ate) {
    }

    private static final Map<UUID, Marca> MARCAS = new HashMap<>();

    public static void marcar(LivingEntity alvo, LivingEntity dono, float parte, int duracao) {
        MARCAS.put(alvo.getUUID(), new Marca(dono.getUUID(), parte, alvo.level().getGameTime() + duracao));
    }

    public static void danoRecebido(LivingEntity alvo, float dano) {
        Marca m = MARCAS.get(alvo.getUUID());
        if (m == null || dano <= 0 || !(alvo.level() instanceof ServerLevel sl)) return;
        if (sl.getGameTime() > m.ate) {
            MARCAS.remove(alvo.getUUID());
            return;
        }
        if (sl.getServer().getPlayerList().getPlayer(m.dono) instanceof ServerPlayer dono) {
            MagicData md = MagicData.getPlayerMagicData(dono);
            md.addMana(dano * m.parte);
            PacketDistributor.sendToPlayer(dono, new SyncManaPacket(md));
            // fiozinho de almas do alvo até o Gusta
            var a = alvo.position().add(0, alvo.getBbHeight() / 2, 0);
            var b = dono.position().add(0, 1.2, 0);
            for (int i = 0; i <= 8; i++) {
                var p = a.lerp(b, i / 8.0);
                sl.sendParticles(ParticleTypes.SOUL, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        if (!alvo.isAlive()) MARCAS.remove(alvo.getUUID());
    }

    public static void limpar() {
        MARCAS.clear();
    }
}
