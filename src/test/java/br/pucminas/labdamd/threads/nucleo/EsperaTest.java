package br.pucminas.labdamd.threads.nucleo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Espera")
class EsperaTest {

    @Test
    @DisplayName("bloqueia a thread por pelo menos a duracao informada")
    void aguardaPeloMenosADuracaoInformada() {
        Duration duracao = Duration.ofMillis(120);

        long inicio = System.nanoTime();
        Espera.de(duracao);
        Duration decorrido = Duration.ofNanos(System.nanoTime() - inicio);

        assertTrue(decorrido.compareTo(duracao) >= 0, "decorrido: " + decorrido.toMillis() + "ms");
    }

    @Test
    @DisplayName("restaura o status de interrupcao em vez de engolir a InterruptedException")
    void restauraStatusDeInterrupcao() {
        Thread.currentThread().interrupt();

        Espera.de(Duration.ofSeconds(10));

        assertTrue(Thread.interrupted());
    }
}
