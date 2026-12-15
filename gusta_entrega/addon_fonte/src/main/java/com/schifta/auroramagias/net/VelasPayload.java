package com.schifta.auroramagias.net;

import com.schifta.auroramagias.AuroraMagias;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Servidor -> quem vê: quantas velas giram em volta de um jogador (0-5) e se a Dívida dele está cheia. */
public record VelasPayload(int entidade, int velas, boolean cheia) implements CustomPacketPayload {
    public static final Type<VelasPayload> TYPE = new Type<>(AuroraMagias.id("velas"));
    public static final StreamCodec<ByteBuf, VelasPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, VelasPayload::entidade,
            ByteBufCodecs.VAR_INT, VelasPayload::velas,
            ByteBufCodecs.BOOL, VelasPayload::cheia,
            VelasPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
