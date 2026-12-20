package com.schifta.blacklilysword.nanobos;

import com.schifta.blacklilysword.nanobos.client.NanoBosClientHandlers;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Pacotes do NanoBo's: animação num jogador e estado do mecha (para a render layer de quem está vendo). */
public final class NanoBosNetwork {
    private NanoBosNetwork() {
    }

    private static ResourceLocation id(String p) {
        return ResourceLocation.fromNamespaceAndPath(NanoBosRegistry.MOD_ID, p);
    }

    public record AnimPayload(int entityId, String anim) implements CustomPacketPayload {
        public static final Type<AnimPayload> TYPE = new Type<>(id("nanobos_anim"));
        public static final StreamCodec<ByteBuf, AnimPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AnimPayload::entityId, ByteBufCodecs.STRING_UTF8, AnimPayload::anim, AnimPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** start/end/done em gameTime; done = 0 quer dizer "sem mecha". grow = tiques do crescer/encolher. */
    public record MechaPayload(int entityId, long start, long end, long done, int grow) implements CustomPacketPayload {
        public static final Type<MechaPayload> TYPE = new Type<>(id("nanobos_mecha"));
        public static final StreamCodec<ByteBuf, MechaPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MechaPayload::entityId, ByteBufCodecs.VAR_LONG, MechaPayload::start,
                ByteBufCodecs.VAR_LONG, MechaPayload::end, ByteBufCodecs.VAR_LONG, MechaPayload::done,
                ByteBufCodecs.VAR_INT, MechaPayload::grow, MechaPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("nanobos1");
        r.playToClient(AnimPayload.TYPE, AnimPayload.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> NanoBosClientHandlers.anim(p.entityId(), p.anim())));
        r.playToClient(MechaPayload.TYPE, MechaPayload.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> NanoBosClientHandlers.mecha(p.entityId(), p.start(), p.end(), p.done(), p.grow())));
    }

    public static void sendAnim(Entity e, String anim) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new AnimPayload(e.getId(), anim));
    }

    static void sendMecha(Entity e, long start, long end, long done, int grow) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new MechaPayload(e.getId(), start, end, done, grow));
    }

    static void sendMechaTo(ServerPlayer viewer, Entity e, long start, long end, long done, int grow) {
        PacketDistributor.sendToPlayer(viewer, new MechaPayload(e.getId(), start, end, done, grow));
    }
}
