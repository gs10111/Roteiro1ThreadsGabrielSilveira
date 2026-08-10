package br.pucminas.labdamd.threads.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Atendimento")
class AtendimentoTest {

    @Test
    @DisplayName("captura os dados da thread que esta executando")
    void capturaDadosDaThreadCorrente() {
        Atendimento atendimento = Atendimento.daThreadCorrente(42);

        assertEquals(42, atendimento.idCliente());
        assertEquals(Thread.currentThread().threadId(), atendimento.idThread());
        assertEquals(Thread.currentThread().getName(), atendimento.nomeThread());
        assertFalse(atendimento.threadVirtual());
    }

    @Test
    @DisplayName("extrai a carrier thread da descricao de uma virtual thread")
    void extraiCarrierDeVirtualThread() {
        Atendimento atendimento = new Atendimento(
                1, 25L, "", "VirtualThread[#25]/runnable@ForkJoinPool-1-worker-3", true);

        assertEquals(Optional.of("ForkJoinPool-1-worker-3"), atendimento.carrier());
    }

    @Test
    @DisplayName("thread de plataforma nao possui carrier")
    void threadDePlataformaNaoTemCarrier() {
        Atendimento atendimento = new Atendimento(
                1, 22L, "Atendente-1", "Thread[#22,Atendente-1,5,main]", false);

        assertTrue(atendimento.carrier().isEmpty());
    }

    @Test
    @DisplayName("identifica corretamente uma virtual thread real")
    void identificaVirtualThreadReal() throws InterruptedException {
        Atendimento[] capturado = new Atendimento[1];

        Thread virtual = Thread.ofVirtual().start(() -> capturado[0] = Atendimento.daThreadCorrente(1));
        virtual.join();

        assertTrue(capturado[0].threadVirtual());
        assertTrue(capturado[0].carrier().isPresent());
    }
}
