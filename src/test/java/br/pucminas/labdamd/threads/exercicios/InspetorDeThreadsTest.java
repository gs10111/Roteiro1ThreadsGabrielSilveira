package br.pucminas.labdamd.threads.exercicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.labdamd.threads.nucleo.Atendimento;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import br.pucminas.labdamd.threads.parted.GuicheParteD;
import br.pucminas.labdamd.threads.partee.GuicheParteE;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Exercicio 2 - Thread.currentThread() na Parte E e uma VirtualThread?")
class InspetorDeThreadsTest {

    private static final Duration DURACAO = Duration.ofMillis(50);

    @Test
    @DisplayName("na Parte E toda thread corrente e do tipo VirtualThread")
    void naParteETodaThreadEhVirtual() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteE(DURACAO).atender(20);

        List<Atendimento> atendimentos = registro.atendimentos();

        assertTrue(atendimentos.stream().allMatch(InspetorDeThreads::ehVirtual));
        assertTrue(atendimentos.stream()
                .allMatch(atendimento -> atendimento.descricaoThread().startsWith("VirtualThread[")));
    }

    @Test
    @DisplayName("na Parte D a thread corrente e uma thread de plataforma do pool")
    void naParteDAThreadEhDePlataforma() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteD(DURACAO, 2).atender(6);

        List<Atendimento> atendimentos = registro.atendimentos();

        assertTrue(atendimentos.stream().noneMatch(InspetorDeThreads::ehVirtual));
        assertTrue(atendimentos.stream()
                .allMatch(atendimento -> atendimento.descricaoThread().startsWith("Thread[")));
    }

    @Test
    @DisplayName("uma virtual thread sem nome mostra a carrier thread que a executou")
    void virtualThreadMostraCarrier() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteE(DURACAO).atender(20);

        Atendimento atendimento = registro.atendimentos().get(0);

        assertEquals("", atendimento.nomeThread());
        assertTrue(atendimento.carrier().orElseThrow().startsWith("ForkJoinPool"));
    }

    @Test
    @DisplayName("o resumo legivel identifica cliente, tipo de thread e carrier")
    void resumoLegivelDoAtendimento() {
        Atendimento atendimento = new Atendimento(
                7, 30L, "", "VirtualThread[#30]/runnable@ForkJoinPool-1-worker-2", true);

        assertEquals(
                "cliente 7 | virtual | carrier ForkJoinPool-1-worker-2",
                InspetorDeThreads.resumo(atendimento));
    }

    @Test
    @DisplayName("o resumo de uma thread de plataforma mostra o nome dela")
    void resumoDeThreadDePlataforma() {
        Atendimento atendimento = new Atendimento(
                3, 22L, "pool-1-thread-2", "Thread[#22,pool-1-thread-2,5,main]", false);

        assertEquals(
                "cliente 3 | plataforma | thread pool-1-thread-2",
                InspetorDeThreads.resumo(atendimento));
    }
}
