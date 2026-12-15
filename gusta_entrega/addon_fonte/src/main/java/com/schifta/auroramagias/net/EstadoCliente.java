package com.schifta.auroramagias.net;

import java.util.HashMap;
import java.util.Map;

/** O que o cliente sabe (sem classes só de cliente aqui, para o servidor poder carregar). */
public final class EstadoCliente {
    private EstadoCliente() {
    }

    /** Dívida do próprio jogador. */
    public static volatile float divida = 0f;

    public record Velas(int velas, boolean cheia) {
    }

    /** Velas dos jogadores em volta, por id de entidade. */
    public static final Map<Integer, Velas> VELAS = new HashMap<>();

    static void velas(VelasPayload p) {
        if (p.velas() <= 0 && !p.cheia()) VELAS.remove(p.entidade());
        else VELAS.put(p.entidade(), new Velas(p.velas(), p.cheia()));
    }
}
