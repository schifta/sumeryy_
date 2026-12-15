package com.schifta.blacklilysword.deus;

import com.schifta.blacklilysword.deus.client.DeusClientHandlers;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/** Pacotes do kit do Deus: animações, quem carrega o relógio e os ajustes da tela. */
public final class DeusNetwork {
    private DeusNetwork() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(DeusRegistry.MOD_ID, path);
    }

    /** Toca uma animação (vazia = para) num jogador. */
    public record AnimPayload(int entityId, String anim) implements CustomPacketPayload {
        public static final Type<AnimPayload> TYPE = new Type<>(id("deus_anim"));
        public static final StreamCodec<ByteBuf, AnimPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AnimPayload::entityId, ByteBufCodecs.STRING_UTF8, AnimPayload::anim, AnimPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Ids dos jogadores que têm o Relógio do Criador no inventário (para desenhar no colete). */
    public record CarriersPayload(List<Integer> ids) implements CustomPacketPayload {
        public static final Type<CarriersPayload> TYPE = new Type<>(id("deus_carriers"));
        public static final StreamCodec<ByteBuf, CarriersPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), CarriersPayload::ids, CarriersPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Tela de ajuste salva: valores para a arma da mão principal. */
    public record SettingsPayload(CompoundTag values) implements CustomPacketPayload {
        public static final Type<SettingsPayload> TYPE = new Type<>(id("deus_settings"));
        public static final StreamCodec<ByteBuf, SettingsPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.COMPOUND_TAG, SettingsPayload::values, SettingsPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("deus1");
        r.playToClient(AnimPayload.TYPE, AnimPayload.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> DeusClientHandlers.anim(p.entityId(), p.anim())));
        r.playToClient(CarriersPayload.TYPE, CarriersPayload.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> DeusClientHandlers.carriers(p.ids())));
        r.playToServer(SettingsPayload.TYPE, SettingsPayload.CODEC, DeusNetwork::onSettings);
    }

    private static void onSettings(SettingsPayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) return;
            if (!DeusSettings.isGod(sp)) {
                sp.displayClientMessage(Component.translatable("deus.blacklilysword.so_op"), true);
                return;
            }
            ItemStack stack = sp.getMainHandItem();
            if (!(stack.getItem() instanceof DeusWeapon)) return;
            DeusSettings.apply(stack, p.values());
            sp.displayClientMessage(Component.translatable("deus.blacklilysword.salvo"), true);
        });
    }

    public static void sendAnim(Entity entity, String anim) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new AnimPayload(entity.getId(), anim));
    }

    static void sendCarriers(net.minecraft.server.level.ServerLevel level, List<Integer> ids) {
        CarriersPayload payload = new CarriersPayload(new ArrayList<>(ids));
        for (ServerPlayer sp : level.players()) PacketDistributor.sendToPlayer(sp, payload);
    }
}
