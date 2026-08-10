package br.pucminas.labdamd.threads.exercicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Exercicio 4 - abordagem ideal para um servidor com milhares de conexoes")
class RecomendadorDeAbordagemTest {

    private final RecomendadorDeAbordagem recomendador = new RecomendadorDeAbordagem();

    @Test
    @DisplayName("milhares de conexoes bloqueantes pedem Virtual Threads")
    void milharesDeConexoesIoBoundPedemVirtualThreads() {
        Recomendacao recomendacao = recomendador.recomendar(10_000, PerfilDeCarga.IO_BOUND);

        assertEquals(Abordagem.VIRTUAL_THREADS, recomendacao.abordagem());
        assertFalse(recomendacao.justificativa().isBlank());
    }

    @Test
    @DisplayName("poucas conexoes bloqueantes ainda cabem em um pool fixo")
    void poucasConexoesIoBoundCabemNoPoolFixo() {
        Recomendacao recomendacao = recomendador.recomendar(50, PerfilDeCarga.IO_BOUND);

        assertEquals(Abordagem.POOL_FIXO, recomendacao.abordagem());
    }

    @Test
    @DisplayName("carga presa em CPU nao ganha nada com Virtual Threads")
    void cargaCpuBoundContinuaNoPoolFixo() {
        Recomendacao recomendacao = recomendador.recomendar(10_000, PerfilDeCarga.CPU_BOUND);

        assertEquals(Abordagem.POOL_FIXO, recomendacao.abordagem());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, 1_000, 50_000})
    @DisplayName("uma thread de SO por cliente nunca e a recomendacao: e o erro da Parte C")
    void nuncaRecomendaUmaThreadDeSoPorCliente(int conexoes) {
        for (PerfilDeCarga perfil : PerfilDeCarga.values()) {
            assertNotEquals(
                    Abordagem.THREAD_POR_CLIENTE,
                    recomendador.recomendar(conexoes, perfil).abordagem());
        }
    }

    @Test
    @DisplayName("numero de conexoes invalido e rejeitado")
    void rejeitaQuantidadeInvalidaDeConexoes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> recomendador.recomendar(0, PerfilDeCarga.IO_BOUND));
    }
}
