package com.schifta.auroramagias.net;

import com.schifta.auroramagias.AuroraMagias;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente -> servidor: botão esquerdo com o grimório na mão (Chama das Almas). */
public record AtaquePayload() implements CustomPacketPayload {
    public static final Type<AtaquePayload> TYPE = new Type<>(AuroraMagias.id("ataque"));
    public static final StreamCodec<ByteBuf, AtaquePayload> CODEC = StreamCodec.unit(new AtaquePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
