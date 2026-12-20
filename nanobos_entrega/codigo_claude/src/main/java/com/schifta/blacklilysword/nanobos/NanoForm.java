package com.schifta.blacklilysword.nanobos;

/** Formas do bracelete. O número é o valor do predicate "blacklilysword:nanobos_form" no modelo. */
public final class NanoForm {
    private NanoForm() {
    }

    public static final int BASE = 0, ESCUDO = 1, CHAVE = 2, PISTAO = 3, BLOCO = 4, EMPERRADO = 5;

    /** Combo de 5 golpes (decidido pelo dono): escudo, chave, escudo, pistão, bloco. */
    public static final int[] COMBO = {ESCUDO, CHAVE, ESCUDO, PISTAO, BLOCO};

    /** Combo do mecha (4 golpes): soco direito, soco esquerdo, escudo, soco duplo. */
    public static final int MECHA_SOCO_D = 0, MECHA_SOCO_E = 1, MECHA_ESCUDO = 2, MECHA_DUPLO = 3, MECHA_STEPS = 4;
}
