package com.schifta.blacklilysword.grimorio;

import com.schifta.blacklilysword.BlackLilySwordMod;
import com.schifta.blacklilysword.config.WeaponConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Tiques, Forja Viva (resistência mágica no Solar) e o pacote do clique esquerdo. */
public final class GrimorioEvents {

    private GrimorioEvents() {
    }

    /** Cliente -> servidor: clique esquerdo com o grimório (ultimate = agachado). */
    public record CastPayload(boolean ultimate) implements CustomPacketPayload {
        public static final Type<CastPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BlackLilySwordMod.MOD_ID, "grimorio_cast"));
        public static final StreamCodec<ByteBuf, CastPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, CastPayload::ultimate, CastPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Servidor -> clientes: este jogador tem o grimório no inventário (mode 0..2) ou não tem mais (-1). */
    public record AstroPayload(int entityId, int mode) implements CustomPacketPayload {
        public static final Type<AstroPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BlackLilySwordMod.MOD_ID, "grimorio_astro"));
        public static final StreamCodec<ByteBuf, AstroPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AstroPayload::entityId, ByteBufCodecs.VAR_INT, AstroPayload::mode, AstroPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Servidor -> clientes: o Eclipse começou (Sol e Lua vão para a frente por `ticks`). */
    public record EclipsePayload(int entityId, int ticks) implements CustomPacketPayload {
        public static final Type<EclipsePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BlackLilySwordMod.MOD_ID, "grimorio_eclipse"));
        public static final StreamCodec<ByteBuf, EclipsePayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, EclipsePayload::entityId, ByteBufCodecs.VAR_INT, EclipsePayload::ticks, EclipsePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Cliente -> servidor: clique esquerdo segurado no Modo Solar (Raio Solar). */
    public record RayPayload(boolean on) implements CustomPacketPayload {
        public static final Type<RayPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BlackLilySwordMod.MOD_ID, "grimorio_ray"));
        public static final StreamCodec<ByteBuf, RayPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, RayPayload::on, RayPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Último estado mandado por jogador, para avisar quando o grimório sai do inventário. */
    static final java.util.Map<java.util.UUID, Integer> SENT = new java.util.HashMap<>();

    /** O grimório no inventário do jogador (mão principal primeiro), ou vazio. */
    public static net.minecraft.world.item.ItemStack find(Player p) {
        if (p.getMainHandItem().getItem() instanceof GrimorioItem) return p.getMainHandItem();
        if (p.getOffhandItem().getItem() instanceof GrimorioItem) return p.getOffhandItem();
        for (net.minecraft.world.item.ItemStack s : p.getInventory().items) {
            if (s.getItem() instanceof GrimorioItem) return s;
        }
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    static void syncAstros(ServerPlayer sp) {
        var stack = find(sp);
        int mode = stack.isEmpty() ? -1 : GrimorioItem.mode(stack);
        Integer last = SENT.get(sp.getUUID());
        // manda sempre a cada 2 s enquanto tiver (quem chega perto também vê) e uma vez quando some
        if (mode < 0 && (last == null || last < 0)) return;
        SENT.put(sp.getUUID(), mode);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(sp, new AstroPayload(sp.getId(), mode));
    }

    @EventBusSubscriber(modid = BlackLilySwordMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void register(RegisterPayloadHandlersEvent event) {
            var r = event.registrar("grimorio1");
            r.playToServer(CastPayload.TYPE, CastPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp) GrimorioAbility.cast(sp, p.ultimate());
            }));
            r.playToServer(RayPayload.TYPE, RayPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp && p.on()) GrimorioAbility.pingRay(sp);
            }));
            r.playToClient(EclipsePayload.TYPE, EclipsePayload.CODEC, (p, ctx) -> ctx.enqueueWork(
                    () -> com.schifta.blacklilysword.grimorio.client.GrimorioClient.onEclipse(p.entityId(), p.ticks())));
            r.playToClient(AstroPayload.TYPE, AstroPayload.CODEC, (p, ctx) -> ctx.enqueueWork(
                    () -> com.schifta.blacklilysword.grimorio.client.GrimorioClient.onAstro(p.entityId(), p.mode())));
        }
    }

    @EventBusSubscriber(modid = BlackLilySwordMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
    public static final class GameBus {
        private GameBus() {
        }

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Post event) {
            GrimorioAbility.tickShots();
            GrimorioAbility.tickBeams(event.getServer());
        }

        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (!(event.getEntity() instanceof ServerPlayer sp)) return;
            GrimorioAbility.tickPlayer(sp);
            if (sp.tickCount % 40 == 0) syncAstros(sp);
        }

        /** Forja Viva: no Modo Solar, menos dano mágico. */
        @SubscribeEvent
        public static void onIncoming(LivingIncomingDamageEvent event) {
            if (!(event.getEntity() instanceof Player p) || !GrimorioAbility.holds(p)) return;
            if (GrimorioItem.mode(p.getMainHandItem()) != GrimorioItem.SOLAR) return;
            var src = event.getSource();
            if (src.is(DamageTypeTags.IS_FIRE)) {
                event.setCanceled(true);
                return;
            }
            if (src.is(DamageTypes.MAGIC) || src.is(DamageTypes.INDIRECT_MAGIC)) {
                event.setAmount((float) (event.getAmount() * (1.0 - WeaponConfig.get("grimorio.solar_magic_resist"))));
            }
        }

        /** Escudo Lunar: a Lua intercepta um projétil vindo no dono. */
        @SubscribeEvent
        public static void onProjectile(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
            if (!(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult ehr)) return;
            if (!(ehr.getEntity() instanceof ServerPlayer sp)) return;
            if (event.getProjectile().getOwner() == sp) return;
            if (GrimorioAbility.tryShield(sp, event.getProjectile())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            GrimorioAbility.forget(event.getEntity());
            SENT.remove(event.getEntity().getUUID());
        }
    }
}
