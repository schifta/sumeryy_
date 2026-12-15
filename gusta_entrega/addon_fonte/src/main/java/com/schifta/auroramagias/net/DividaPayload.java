package com.schifta.auroramagias.net;

import com.schifta.auroramagias.AuroraMagias;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Servidor -> dono: valor da Dívida (0-100). */
public record DividaPayload(float valor) implements CustomPacketPayload {
    public static final Type<DividaPayload> TYPE = new Type<>(AuroraMagias.id("divida"));
    public static final StreamCodec<ByteBuf, DividaPayload> CODEC = ByteBufCodecs.FLOAT.map(DividaPayload::new, DividaPayload::valor);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
