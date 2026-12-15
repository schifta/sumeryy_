package com.schifta.auroramagias.gusta;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.pacto.entity.ChamaAlmaProjectile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Chama das Almas: o ataque normal do grimório (botão esquerdo). Não gasta mana. */
public final class Chama {
    private Chama() {
    }

    private static final Map<UUID, Long> PRONTO_EM = new HashMap<>();

    public static float dano(int nivel) {
        float a = PactoConfig.CHAMA_DANO_NV1.get().floatValue(), b = PactoConfig.CHAMA_DANO_NV5.get().floatValue();
        return a + (b - a) * (nivel - 1) / 4f;
    }

    public static void atirar(Player player) {
        if (!(player instanceof ServerPlayer p) || p.isSpectator() || !p.isAlive()) return;
        ItemStack livro = p.getMainHandItem();
        if (!GustaBook.is(livro)) return;
        long agora = p.level().getGameTime();
        if (agora < PRONTO_EM.getOrDefault(p.getUUID(), 0L)) return;
        PRONTO_EM.put(p.getUUID(), agora + PactoConfig.CHAMA_INTERVALO.get());
        int nivel = GustaBook.nivel(livro);
        p.level().addFreshEntity(ChamaAlmaProjectile.criar(p.level(), p, dano(nivel), nivel));
        p.level().playSound(null, p.getX(), p.getEyeY(), p.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.5f, 1.6f);
        p.swing(InteractionHand.MAIN_HAND, true);
    }

    public static void sair(Player p) {
        PRONTO_EM.remove(p.getUUID());
    }
}
