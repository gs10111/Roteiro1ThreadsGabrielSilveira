package br.pucminas.labdamd.threads.exercicios;

public final class RecomendadorDeAbordagem {

    public static final int LIMITE_CONFORTAVEL_DE_THREADS_DE_SO = 1_000;

    public Recomendacao recomendar(int conexoesSimultaneas, PerfilDeCarga perfil) {
        if (conexoesSimultaneas <= 0) {
            throw new IllegalArgumentException(
                    "conexoes simultaneas deve ser positivo: " + conexoesSimultaneas);
        }

        if (perfil == PerfilDeCarga.CPU_BOUND) {
            return new Recomendacao(
                    Abordagem.POOL_FIXO,
                    "carga presa em CPU nao ganha com mais threads: o paralelismo real e limitado"
                            + " pelos nucleos disponiveis ("
                            + Runtime.getRuntime().availableProcessors()
                            + " nesta maquina), e uma virtual thread bloqueada em calculo nao"
                            + " libera a carrier thread");
        }

        if (conexoesSimultaneas >= LIMITE_CONFORTAVEL_DE_THREADS_DE_SO) {
            return new Recomendacao(
                    Abordagem.VIRTUAL_THREADS,
                    conexoesSimultaneas + " conexoes bloqueantes exigiriam " + conexoesSimultaneas
                            + " threads de SO no modelo classico, o que esbarra no limite visto na"
                            + " Parte C; a virtual thread desmonta da carrier durante a espera de"
                            + " I/O e o custo por conexao cai para alguns KB de heap");
        }

        return new Recomendacao(
                Abordagem.POOL_FIXO,
                conexoesSimultaneas + " conexoes cabem com folga em um pool fixo de threads de SO,"
                        + " que ja limita o consumo de memoria e evita o custo de criar uma thread"
                        + " por requisicao");
    }
}
