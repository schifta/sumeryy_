package com.schifta.auroramagias;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Números ajustáveis (config/aurora_magias-server.toml no mundo / servidor).
 * Mana, recarga e poder de cada magia ficam no config do próprio Iron's Spells (irons_spellbooks-server.toml).
 */
public final class PactoConfig {
    private PactoConfig() {
    }

    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    // ---------------------------------------------------------------- Chama das Almas (ataque normal do grimório)
    public static final ModConfigSpec.DoubleValue CHAMA_DANO_NV1;
    public static final ModConfigSpec.DoubleValue CHAMA_DANO_NV5;
    public static final ModConfigSpec.IntValue CHAMA_INTERVALO;
    public static final ModConfigSpec.DoubleValue CHAMA_IGNORA_ARMADURA;
    public static final ModConfigSpec.IntValue FOGO_DURACAO;

    // ---------------------------------------------------------------- nível do grimório que libera cada magia
    public static final ModConfigSpec.IntValue NV_CORRENTES, NV_ESCUDO, NV_VELA, NV_PAGAMENTO, NV_BRACO, NV_PASSO,
            NV_OLHO, NV_COBRANCA, NV_ABERTURA;

    // ---------------------------------------------------------------- Dívida
    public static final ModConfigSpec.IntValue DIVIDA_CORRENTES, DIVIDA_VELA, DIVIDA_PAGAMENTO, DIVIDA_BRACO, DIVIDA_PASSO,
            DIVIDA_OLHO, DIVIDA_COBRANCA;
    public static final ModConfigSpec.IntValue DIVIDA_JANELA;
    public static final ModConfigSpec.DoubleValue DIVIDA_COBRA_VIDA;
    public static final ModConfigSpec.DoubleValue DIVIDA_ABERTURA_COBRA_VIDA;
    public static final ModConfigSpec.IntValue DIVIDA_ESQUECE_APOS;
    public static final ModConfigSpec.IntValue DIVIDA_ESQUECE_INTERVALO;

    // ---------------------------------------------------------------- velas
    public static final ModConfigSpec.BooleanValue VELAS_LIGADAS;

    static {
        B.comment("Chama das Almas: ataque normal (botao esquerdo) com o grimorio do Gusta na mao. Nao gasta mana.").push("chama_das_almas");
        CHAMA_DANO_NV1 = B.comment("Dano por tiro no nivel 1 do grimorio").defineInRange("dano_nv1", 11.0, 0, 1000);
        CHAMA_DANO_NV5 = B.comment("Dano por tiro no nivel 5 (niveis 2-4 ficam no meio)").defineInRange("dano_nv5", 22.0, 0, 1000);
        CHAMA_INTERVALO = B.comment("Ticks entre tiros (20 = 1 s)").defineInRange("intervalo_ticks", 14, 1, 200);
        CHAMA_IGNORA_ARMADURA = B.comment("Parte do dano que ignora armadura (0.3 = 30%)").defineInRange("ignora_armadura", 0.3, 0, 1);
        FOGO_DURACAO = B.comment("Duracao do fogo espiritual em ticks (dano 2/s no nv1 ate 4/s no nv5)").defineInRange("fogo_espiritual_ticks", 60, 0, 1200);
        B.pop();

        B.comment("Nivel do grimorio (1-5) em que cada magia aparece na roda do Iron's").push("liberar_no_nivel");
        NV_CORRENTES = B.defineInRange("correntes_do_pacto", 1, 1, 5);
        NV_ESCUDO = B.defineInRange("escudo_runico", 1, 1, 5);
        NV_VELA = B.defineInRange("vela_votiva", 2, 1, 5);
        NV_PAGAMENTO = B.defineInRange("pagamento", 2, 1, 5);
        NV_BRACO = B.defineInRange("braco_do_outro_lado", 3, 1, 5);
        NV_PASSO = B.defineInRange("passo_pelo_veu", 3, 1, 5);
        NV_OLHO = B.defineInRange("olho_do_veu", 4, 1, 5);
        NV_COBRANCA = B.defineInRange("cobranca", 4, 1, 5);
        NV_ABERTURA = B.defineInRange("abertura_do_veu", 5, 1, 5);
        B.pop();

        B.comment("Divida (0-100): enche com as magias fortes. Cheia = olho vermelho; se a Abertura do Veu nao for usada a tempo, o livro cobra.").push("divida");
        DIVIDA_CORRENTES = B.defineInRange("correntes_do_pacto", 10, 0, 100);
        DIVIDA_VELA = B.defineInRange("vela_votiva", 10, 0, 100);
        DIVIDA_PAGAMENTO = B.defineInRange("pagamento", 25, 0, 100);
        DIVIDA_BRACO = B.defineInRange("braco_do_outro_lado", 15, 0, 100);
        DIVIDA_PASSO = B.defineInRange("passo_pelo_veu", 8, 0, 100);
        DIVIDA_OLHO = B.defineInRange("olho_do_veu", 5, 0, 100);
        DIVIDA_COBRANCA = B.defineInRange("cobranca", 10, 0, 100);
        DIVIDA_JANELA = B.comment("Ticks que ele tem para usar a Abertura do Veu depois que a Divida enche").defineInRange("janela_ticks", 160, 0, 6000);
        DIVIDA_COBRA_VIDA = B.comment("Quanto da vida maxima o livro cobra se a janela passar (nunca mata: deixa 1 de vida)").defineInRange("cobra_vida", 0.25, 0, 1);
        DIVIDA_ABERTURA_COBRA_VIDA = B.comment("Quanto da vida maxima a Abertura do Veu cobra ao ser usada").defineInRange("abertura_cobra_vida", 0.12, 0, 1);
        DIVIDA_ESQUECE_APOS = B.comment("Ticks sem usar magia forte ate a Divida comecar a baixar").defineInRange("esquece_apos_ticks", 200, 0, 72000);
        DIVIDA_ESQUECE_INTERVALO = B.comment("Baixa 1 ponto a cada tantos ticks").defineInRange("esquece_intervalo_ticks", 40, 1, 72000);
        B.pop();

        B.push("velas");
        VELAS_LIGADAS = B.comment("Velas girando em volta do Gusta (1 a cada 20% de mana) com o grimorio no inventario").define("ligadas", true);
        B.pop();
    }

    public static final ModConfigSpec SPEC = B.build();
}
