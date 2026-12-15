package com.schifta.auroramagias.gusta;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.net.DividaPayload;
import com.schifta.auroramagias.pacto.PactoDamage;
import com.schifta.auroramagias.pacto.PactoRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Dívida do pacto (0 a 100). As magias fortes somam; parado ela baixa devagar.
 * Cheia: o olho fica vermelho e ele tem alguns segundos para usar a Abertura do Véu; se não usar, o livro cobra.
 */
public final class Divida {
    private Divida() {
    }

    public static final float MAX = 100f;
    private static final Map<UUID, Long> ULTIMA_SOMA = new HashMap<>();
    private static final Map<UUID, Long> CHEIA_DESDE = new HashMap<>();

    public static float get(Player p) {
        return p.getData(PactoRegistry.DIVIDA);
    }

    public static boolean cheia(Player p) {
        return get(p) >= MAX;
    }

    public static void set(Player p, float v) {
        float novo = Math.max(0, Math.min(MAX, v));
        float antes = get(p);
        p.setData(PactoRegistry.DIVIDA, novo);
        if (novo >= MAX && antes < MAX) {
            CHEIA_DESDE.put(p.getUUID(), p.level().getGameTime());
            if (p instanceof ServerPlayer sp) {
                sp.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("ui.aurora_magias.divida_cheia").withStyle(ChatFormatting.DARK_RED)));
                sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.5f, 0.8f);
            }
        }
        if (novo < MAX) CHEIA_DESDE.remove(p.getUUID());
        if (p instanceof ServerPlayer sp) sync(sp);
    }

    public static void add(Player p, float v) {
        ULTIMA_SOMA.put(p.getUUID(), p.level().getGameTime());
        set(p, get(p) + v);
    }

    public static void zerar(Player p) {
        set(p, 0);
    }

    public static void sync(ServerPlayer sp) {
        PacketDistributor.sendToPlayer(sp, new DividaPayload(get(sp)));
    }

    /** Uma vez por tick para cada jogador no servidor. */
    public static void tick(ServerPlayer p) {
        float d = get(p);
        if (d <= 0) return;
        long agora = p.level().getGameTime();
        if (d >= MAX) {
            long desde = CHEIA_DESDE.computeIfAbsent(p.getUUID(), k -> agora);
            if (agora - desde >= PactoConfig.DIVIDA_JANELA.get()) cobrar(p);
            return;
        }
        long ultima = ULTIMA_SOMA.getOrDefault(p.getUUID(), 0L);
        if (agora - ultima > PactoConfig.DIVIDA_ESQUECE_APOS.get() && agora % PactoConfig.DIVIDA_ESQUECE_INTERVALO.get() == 0) {
            set(p, d - 1);
        }
    }

    /** O livro cobra a dívida: tira vida (sem matar), dá fome e zera. */
    public static void cobrar(ServerPlayer p) {
        ServerLevel sl = p.serverLevel();
        float custo = Math.min(p.getMaxHealth() * PactoConfig.DIVIDA_COBRA_VIDA.get().floatValue(), p.getHealth() - 1);
        if (custo > 0) {
            p.invulnerableTime = 0;
            p.hurt(PactoDamage.de(sl, null, null), custo);
        }
        p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
        sl.playSound(null, p.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 0.6f, 1.4f);
        p.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("ui.aurora_magias.divida_cobrada").withStyle(ChatFormatting.DARK_RED)));
        zerar(p);
    }

    public static void sair(Player p) {
        ULTIMA_SOMA.remove(p.getUUID());
        CHEIA_DESDE.remove(p.getUUID());
    }
}
