package com.schifta.blacklilysword.deus;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Ajustes das armas do Deus, guardados no próprio item (CUSTOM_DATA, chaves "deus_*").
 * A tela de ajuste (tecla em Controles) muda esses valores.
 */
public final class DeusSettings {
    private DeusSettings() {
    }

    /** Valores da barra de dano (bengala e meteoro). */
    public static final int[] DAMAGE_STEPS = {0, 5, 10, 20, 50, 100, 200, 500, 1000, 5000, 10000};

    public static final String DANO = "deus_dano";          // índice em DAMAGE_STEPS
    public static final String MAGICO = "deus_magico";      // boolean
    public static final String RAIO_EXPLOSAO = "deus_raio_explosao"; // meteoro, blocos
    public static final String MODO = "deus_modo";          // relógio: 0 parar, 1 acelerar, 2 voltar
    public static final String AREA = "deus_area";          // relógio: raio em blocos
    public static final String VOLTA = "deus_volta";        // relógio: segundos que volta
    public static final String DURACAO = "deus_duracao";    // relógio: segundos parado/acelerado

    public static final int MODE_STOP = 0, MODE_FAST = 1, MODE_BACK = 2;
    public static final int AREA_MIN = 3, AREA_MAX = 64, VOLTA_MAX = 60, DURACAO_MAX = 60, RAIO_MAX = 10;

    public static CompoundTag tag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static int getInt(ItemStack stack, String key, int def) {
        CompoundTag t = tag(stack);
        return t.contains(key) ? t.getInt(key) : def;
    }

    public static boolean getBool(ItemStack stack, String key, boolean def) {
        CompoundTag t = tag(stack);
        return t.contains(key) ? t.getBoolean(key) : def;
    }

    public static int damageIndex(ItemStack stack) {
        return Mth.clamp(getInt(stack, DANO, 2), 0, DAMAGE_STEPS.length - 1);
    }

    public static float damage(ItemStack stack) {
        return DAMAGE_STEPS[damageIndex(stack)];
    }

    public static boolean magic(ItemStack stack) {
        return getBool(stack, MAGICO, false);
    }

    public static int mode(ItemStack stack) {
        return Mth.clamp(getInt(stack, MODO, MODE_STOP), 0, 2);
    }

    public static int area(ItemStack stack) {
        return Mth.clamp(getInt(stack, AREA, 12), AREA_MIN, AREA_MAX);
    }

    public static int volta(ItemStack stack) {
        return Mth.clamp(getInt(stack, VOLTA, 10), 1, VOLTA_MAX);
    }

    public static int duracao(ItemStack stack) {
        return Mth.clamp(getInt(stack, DURACAO, 10), 1, DURACAO_MAX);
    }

    public static int raioExplosao(ItemStack stack) {
        return Mth.clamp(getInt(stack, RAIO_EXPLOSAO, 4), 1, RAIO_MAX);
    }

    /** Grava só as chaves conhecidas, já limitadas. Chamado no servidor quando a tela é salva. */
    public static void apply(ItemStack stack, CompoundTag in) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> {
            if (in.contains(DANO)) t.putInt(DANO, Mth.clamp(in.getInt(DANO), 0, DAMAGE_STEPS.length - 1));
            if (in.contains(MAGICO)) t.putBoolean(MAGICO, in.getBoolean(MAGICO));
            if (in.contains(RAIO_EXPLOSAO)) t.putInt(RAIO_EXPLOSAO, Mth.clamp(in.getInt(RAIO_EXPLOSAO), 1, RAIO_MAX));
            if (in.contains(MODO)) t.putInt(MODO, Mth.clamp(in.getInt(MODO), 0, 2));
            if (in.contains(AREA)) t.putInt(AREA, Mth.clamp(in.getInt(AREA), AREA_MIN, AREA_MAX));
            if (in.contains(VOLTA)) t.putInt(VOLTA, Mth.clamp(in.getInt(VOLTA), 1, VOLTA_MAX));
            if (in.contains(DURACAO)) t.putInt(DURACAO, Mth.clamp(in.getInt(DURACAO), 1, DURACAO_MAX));
        });
    }

    public static void setInt(ItemStack stack, String key, int value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.putInt(key, value));
    }

    /** Só operador (nível 2) usa as armas do Deus. */
    public static boolean isGod(Player player) {
        return player.hasPermissions(2);
    }
}
