package com.schifta.auroramagias.gusta;

import com.schifta.auroramagias.PactoConfig;
import com.schifta.auroramagias.net.VelasPayload;
import com.schifta.auroramagias.pacto.Tarefas;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.network.EquipmentChangedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Liga o grimório do Gusta ao Iron's Spells e cuida da Dívida, selos, cobrança e velas. */
public final class GustaEvents {
    private GustaEvents() {
    }

    /** Começa com "spellbook" para o Iron's tratar como livro de magias (gasta mana e respeita recarga). */
    public static final String SLOT = "spellbook_gusta";

    private static final Map<UUID, Integer> VELAS_ENVIADAS = new HashMap<>();

    public static void register(IEventBus bus) {
        bus.addListener(GustaEvents::roda);
        bus.addListener(GustaEvents::trocouItem);
        bus.addListener(GustaEvents::tickServidor);
        bus.addListener(GustaEvents::tickJogador);
        bus.addListener(GustaEvents::danoChegando);
        bus.addListener(GustaEvents::danoFeito);
        bus.addListener(GustaEvents::entrou);
        bus.addListener(GustaEvents::saiu);
        bus.addListener(GustaEvents::comecouVer);
        bus.addListener(GustaEvents::parou);
    }

    /** Põe as magias liberadas pelo nível do grimório na roda do Iron's enquanto ele estiver numa das mãos. */
    private static void roda(SpellSelectionManager.SpellSelectionEvent e) {
        Player p = e.getEntity();
        InteractionHand mao = GustaBook.mao(p);
        if (mao == null) return;
        int nivel = GustaBook.nivel(p.getItemInHand(mao));
        List<AbstractSpell> spells = GustaBook.liberadas(nivel);
        for (int i = 0; i < spells.size(); i++) {
            e.addSelectionOption(new SpellData(spells.get(i), nivel), SLOT, i);
        }
    }

    /** O grimório não é um item do Iron's, então avisamos o cliente para refazer a roda quando ele entra/sai da mão. */
    private static void trocouItem(LivingEquipmentChangeEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp && (GustaBook.is(e.getFrom()) || GustaBook.is(e.getTo()))) {
            PacketDistributor.sendToPlayer(sp, new EquipmentChangedPacket());
        }
    }

    private static void tickServidor(ServerTickEvent.Post e) {
        Tarefas.tick();
        Selos.tick(e.getServer().getTickCount());
    }

    private static void tickJogador(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;
        Divida.tick(sp);
        if (sp.tickCount % 10 != 0) return;
        int velas = 0;
        if (PactoConfig.VELAS_LIGADAS.get() && GustaBook.noInventario(sp)) {
            float max = (float) sp.getAttributeValue(AttributeRegistry.MAX_MANA);
            float mana = MagicData.getPlayerMagicData(sp).getMana();
            velas = max <= 0 ? 0 : Math.max(0, Math.min(5, (int) Math.floor(mana / max * 5 + 1e-4)));
        }
        int codigo = velas + (Divida.cheia(sp) ? 10 : 0);
        Integer antes = VELAS_ENVIADAS.get(sp.getUUID());
        if (antes == null || antes != codigo) {
            VELAS_ENVIADAS.put(sp.getUUID(), codigo);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(sp, new VelasPayload(sp.getId(), velas, Divida.cheia(sp)));
        }
    }

    private static void danoChegando(LivingIncomingDamageEvent e) {
        if (e.getEntity().level().isClientSide) return;
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (Selos.quantos(e.getEntity()) > 0 && Selos.consumir(e.getEntity())) e.setCanceled(true);
    }

    private static void danoFeito(LivingDamageEvent.Post e) {
        if (!e.getEntity().level().isClientSide) Cobrancas.danoRecebido(e.getEntity(), e.getNewDamage());
    }

    private static void entrou(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) Divida.sync(sp);
    }

    private static void saiu(PlayerEvent.PlayerLoggedOutEvent e) {
        Divida.sair(e.getEntity());
        Chama.sair(e.getEntity());
        VELAS_ENVIADAS.remove(e.getEntity().getUUID());
    }

    private static void comecouVer(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer alvo && e.getEntity() instanceof ServerPlayer quem) {
            Integer c = VELAS_ENVIADAS.get(alvo.getUUID());
            if (c != null) PacketDistributor.sendToPlayer(quem, new VelasPayload(alvo.getId(), c % 10, c >= 10));
        }
    }

    private static void parou(ServerStoppedEvent e) {
        Tarefas.limpar();
        Selos.limpar();
        Cobrancas.limpar();
        VELAS_ENVIADAS.clear();
    }
}
