package com.schifta.blacklilysword.nanobos;

/**
 * Nomes das animações do playerAnimator que o código toca (camada 3000), em
 * assets/blacklilysword/player_animations/. Os golpes do combo ficam no weapon_attributes do Better Combat
 * (data/blacklilysword/weapon_attributes/nanobos.json e nanobos_mecha.json). Mude os nomes aqui se as
 * animações tiverem outro "name".
 */
public final class NanoBosAnims {
    private NanoBosAnims() {
    }

    /** Olha para o bracelete e dá dois tapas nele (~20 tiques). */
    public static final String EMPERROU = "nanobos_emperrou";
    /** Nanobots se espalhando e o corpo crescendo (dura nanobos.mecha_grow_s). */
    public static final String MECHA_CRESCER = "nanobos_mecha_crescer";
    /** O contrário, no fim do mecha. */
    public static final String MECHA_ENCOLHER = "nanobos_mecha_encolher";
    /** Volta ao bracelete padrão depois de ~3 s sem golpear (sacudida do pulso). */
    public static final String DESMONTAR = "nanobos_desmontar";
}
