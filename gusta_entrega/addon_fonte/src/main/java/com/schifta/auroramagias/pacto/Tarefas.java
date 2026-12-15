package com.schifta.auroramagias.pacto;

import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Efeitos que duram alguns ticks no servidor (braços surgindo em sequência, fenda da Abertura, correntes...).
 * Cada tarefa recebe o tick atual (0, 1, 2...) e devolve false para terminar antes da hora.
 */
public final class Tarefas {
    private Tarefas() {
    }

    @FunctionalInterface
    public interface PorTick {
        boolean tick(int t);
    }

    private record Tarefa(ServerLevel level, int duracao, PorTick acao, int[] t) {
    }

    private static final List<Tarefa> ATIVAS = new ArrayList<>();
    private static final List<Tarefa> NOVAS = new ArrayList<>();

    public static void agendar(ServerLevel level, int duracaoTicks, PorTick acao) {
        NOVAS.add(new Tarefa(level, duracaoTicks, acao, new int[]{0}));
    }

    /** Chamado no fim de cada tick do servidor. */
    public static void tick() {
        ATIVAS.addAll(NOVAS);
        NOVAS.clear();
        Iterator<Tarefa> it = ATIVAS.iterator();
        while (it.hasNext()) {
            Tarefa tf = it.next();
            boolean continua;
            try {
                continua = tf.acao.tick(tf.t[0]);
            } catch (Exception e) {
                com.schifta.auroramagias.AuroraMagias.LOGGER.warn("Tarefa do Pacto falhou", e);
                continua = false;
            }
            tf.t[0]++;
            if (!continua || tf.t[0] >= tf.duracao) it.remove();
        }
    }

    public static void limpar() {
        ATIVAS.clear();
        NOVAS.clear();
    }
}
