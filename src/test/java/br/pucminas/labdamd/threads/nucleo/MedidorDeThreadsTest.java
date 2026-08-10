package br.pucminas.labdamd.threads.nucleo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MedidorDeThreads")
class MedidorDeThreadsTest {

    @Test
    @DisplayName("mede o pico de threads vivas durante a execucao da tarefa")
    void medePicoDeThreadsVivas() throws InterruptedException {
        int threadsCriadas = 200;

        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> {
            List<Thread> threads = new ArrayList<>();
            for (int i = 0; i < threadsCriadas; i++) {
                Thread thread = new Thread(() -> Espera.de(Duration.ofMillis(300)));
                thread.start();
                threads.add(thread);
            }
            for (Thread thread : threads) {
                thread.join();
            }
        });

        assertTrue(
                medicao.threadsAdicionais() >= threadsCriadas * 9 / 10,
                "threads adicionais medidas: " + medicao.threadsAdicionais());
    }

    @Test
    @DisplayName("registra o tempo decorrido da tarefa medida")
    void registraTempoDecorrido() throws InterruptedException {
        Duration duracao = Duration.ofMillis(150);

        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> Espera.de(duracao));

        assertTrue(medicao.duracao().compareTo(duracao) >= 0);
    }

    @Test
    @DisplayName("uma tarefa que nao cria threads nao faz o pico do processo subir")
    void tarefaSemThreadsNaoAumentaOPico() throws InterruptedException {
        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> Espera.de(Duration.ofMillis(50)));

        assertTrue(
                medicao.threadsAdicionais() <= 2,
                "threads adicionais medidas: " + medicao.threadsAdicionais());
    }
}
