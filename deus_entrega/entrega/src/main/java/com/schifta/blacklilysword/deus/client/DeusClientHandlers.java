package com.schifta.blacklilysword.deus.client;

import java.util.List;

/** Recebe os pacotes do servidor (só roda no cliente). */
public final class DeusClientHandlers {
    private DeusClientHandlers() {
    }

    public static void anim(int entityId, String anim) {
        DeusClient.onActionAnim(entityId, anim);
    }

    public static void carriers(List<Integer> ids) {
        DeusClient.setCarriers(ids);
    }
}
