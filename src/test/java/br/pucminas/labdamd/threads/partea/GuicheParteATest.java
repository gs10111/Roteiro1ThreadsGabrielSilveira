package br.pucminas.labdamd.threads.partea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Parte A - GuicheParteA")
class GuicheParteATest {

    private static final Duration DURACAO = Duration.ofMillis(200);

    @Test
    @DisplayName("atende todos os clientes exatamente uma vez")
    void atendeTodosOsClientes() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteA(DURACAO).atender(5);

        assertEquals(5, registro.total());
        assertEquals(Set.of(1, 2, 3, 4, 5), registro.clientesAtendidos());
    }

    @Test
    @DisplayName("usa uma thread de SO diferente para cada cliente")
    void usaUmaThreadPorCliente() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteA(DURACAO).atender(5);

        assertEquals(5, registro.idsDeThreadsUtilizadas().size());
        assertEquals(
                Set.of("Atendente-1", "Atendente-2", "Atendente-3", "Atendente-4", "Atendente-5"),
                registro.nomesDeThreadsUtilizadas());
    }

    @Test
    @DisplayName("os 5 atendimentos levam ~1 duracao e nao 5 duracoes: rodam em paralelo")
    void atendimentosAcontecemEmParalelo() throws InterruptedException {
        GuicheParteA guiche = new GuicheParteA(DURACAO);

        long inicio = System.nanoTime();
        guiche.atender(5);
        Duration decorrido = Duration.ofNanos(System.nanoTime() - inicio);

        assertTrue(decorrido.compareTo(DURACAO) >= 0);
        assertTrue(
                decorrido.compareTo(DURACAO.multipliedBy(3)) < 0,
                "esperado paralelo (~" + DURACAO.toMillis() + "ms), decorrido "
                        + decorrido.toMillis() + "ms");
    }

    @Test
    @DisplayName("join() garante que nenhum atendimento fica pela metade")
    void joinGaranteTerminoDeTodosOsAtendimentos() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteA(DURACAO).atender(10);

        assertEquals(10, registro.total());
    }
}
