package com.schifta.blacklilysword.nanobos;

import com.schifta.blacklilysword.config.WeaponConfig;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Números do NanoBo's. Os valores moram no WeaponConfig (grupo "NanoBo's (Lumen)", tela /schiftaswords e
 * config/schiftaswords.json) depois que as linhas do LEIA-ME forem coladas lá. Enquanto não forem, usa os padrões
 * daqui, então a arma funciona do mesmo jeito.
 */
public final class NanoBosCfg {
    private NanoBosCfg() {
    }

    static final Map<String, Double> DEF = new LinkedHashMap<>();
    private static Set<String> known;

    private static void d(String k, double v) {
        DEF.put(k, v);
    }

    private static void lv(String k, double a, double b) {
        d(k + "_lv1", a);
        d(k + "_lv5", b);
    }

    static {
        // bracelete
        lv("nanobos.damage", 18, 36);
        lv("nanobos.speed", 1.0, 1.2);
        d("nanobos.jam_chance", 0.005);
        d("nanobos.jam_seconds", 1);
        d("nanobos.idle_reset", 3);
        lv("nanobos.block_reduction", 0.7, 1.0);
        d("nanobos.shield_resist_s", 1.5);
        d("nanobos.knock_shield", 0.6);
        d("nanobos.knock_pistao", 1.4);
        d("nanobos.bloco_radius", 2.5);
        d("nanobos.bloco_ratio", 0.5);
        d("nanobos.energy_fill_s", 120);
        d("nanobos.bc_offset", 0);
        // mecha
        d("nanobos.mecha_seconds", 60);
        d("nanobos.mecha_scale", 1.3);
        d("nanobos.mecha_grow_s", 2);
        lv("nanobos.mecha_damage_mult", 1.3, 1.5);
        lv("nanobos.mecha_resist", 0.4, 0.6);
        d("nanobos.mecha_speed", -0.1);
        d("nanobos.mecha_step", 0.5);
        d("nanobos.mecha_radius", 3);
        d("nanobos.mecha_block_reduction", 1.0);
    }

    private static boolean inWeaponConfig(String key) {
        if (known == null) known = WeaponConfig.entries().stream().map(WeaponConfig.Entry::key).collect(Collectors.toSet());
        return known.contains(key);
    }

    public static double get(String key) {
        if (inWeaponConfig(key)) return WeaponConfig.get(key);
        Double v = DEF.get(key);
        return v == null ? 0 : v;
    }

    public static int ticks(String secondsKey) {
        return (int) Math.round(get(secondsKey) * 20.0);
    }

    public static double lvl(String base, int level) {
        double t = (Math.max(1, Math.min(5, level)) - 1) / 4.0;
        double a = get(base + "_lv1"), b = get(base + "_lv5");
        return a + (b - a) * t;
    }
}
