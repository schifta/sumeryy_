package com.schifta.auroramagias.net;

import com.schifta.auroramagias.gusta.Chama;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class AuroraNet {
    private AuroraNet() {
    }

    public static void register(RegisterPayloadHandlersEvent e) {
        PayloadRegistrar r = e.registrar("1");
        r.playToServer(AtaquePayload.TYPE, AtaquePayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> Chama.atirar(ctx.player())));
        r.playToClient(DividaPayload.TYPE, DividaPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> EstadoCliente.divida = p.valor()));
        r.playToClient(VelasPayload.TYPE, VelasPayload.CODEC, (p, ctx) -> ctx.enqueueWork(() -> EstadoCliente.velas(p)));
    }
}
