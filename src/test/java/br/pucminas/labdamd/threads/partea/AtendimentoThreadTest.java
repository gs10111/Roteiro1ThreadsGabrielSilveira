package br.pucminas.labdamd.threads.partea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Parte A - AtendimentoThread (extends Thread)")
class AtendimentoThreadTest {

    @Test
    @DisplayName("start() executa o atendimento em uma nova thread de SO")
    void startExecutaEmOutraThread() throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        AtendimentoThread atendimento = new AtendimentoThread(1, registro, Duration.ZERO);
        atendimento.setName("Atendente-1");

        atendimento.start();
        atendimento.join();

        assertEquals(Thread.State.TERMINATED, atendimento.getState());
        assertNotEquals(
                Thread.currentThread().threadId(),
                registro.atendimentos().get(0).idThread());
        assertEquals("Atendente-1", registro.atendimentos().get(0).nomeThread());
    }

    @Test
    @DisplayName("run() nao cria thread alguma: executa na thread chamadora")
    void runExecutaNaThreadChamadora() {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        AtendimentoThread atendimento = new AtendimentoThread(1, registro, Duration.ZERO);

        atendimento.run();

        assertEquals(Thread.State.NEW, atendimento.getState());
        assertEquals(
                Thread.currentThread().threadId(),
                registro.atendimentos().get(0).idThread());
    }

    @Test
    @DisplayName("a thread criada e uma thread de plataforma, nao virtual")
    void threadCriadaEhDePlataforma() throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        AtendimentoThread atendimento = new AtendimentoThread(1, registro, Duration.ZERO);

        atendimento.start();
        atendimento.join();

        assertEquals(false, registro.atendimentos().get(0).threadVirtual());
    }
}
