package com.schifta.blacklilysword.nanobos.client;

/** Recebe os pacotes do servidor (só roda no cliente). */
public final class NanoBosClientHandlers {
    private NanoBosClientHandlers() {
    }

    public static void anim(int entityId, String anim) {
        NanoBosClient.playAnim(entityId, anim);
    }

    public static void mecha(int entityId, long start, long end, long done, int grow) {
        NanoBosClient.setMecha(entityId, start, end, done, grow);
    }
}
