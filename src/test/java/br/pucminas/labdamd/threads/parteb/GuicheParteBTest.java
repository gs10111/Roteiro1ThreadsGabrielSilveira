package br.pucminas.labdamd.threads.parteb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Parte B - GuicheParteB")
class GuicheParteBTest {

    private static final Duration DURACAO = Duration.ofMillis(200);

    @Test
    @DisplayName("atende todos os clientes exatamente uma vez")
    void atendeTodosOsClientes() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteB(DURACAO).atender(5);

        assertEquals(5, registro.total());
        assertEquals(Set.of(1, 2, 3, 4, 5), registro.clientesAtendidos());
    }

    @Test
    @DisplayName("nomeia cada thread no momento da criacao")
    void nomeiaAsThreadsNaCriacao() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteB(DURACAO).atender(3);

        assertEquals(
                Set.of("Atendente-1", "Atendente-2", "Atendente-3"),
                registro.nomesDeThreadsUtilizadas());
    }

    @Test
    @DisplayName("entrega o mesmo resultado da Parte A com uma thread de SO por cliente")
    void equivaleAoResultadoDaParteA() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteB(DURACAO).atender(5);

        assertEquals(5, registro.idsDeThreadsUtilizadas().size());
        assertEquals(0, registro.quantidadeDeAtendimentosVirtuais());
    }

    @Test
    @DisplayName("os atendimentos rodam em paralelo")
    void atendimentosAcontecemEmParalelo() throws InterruptedException {
        long inicio = System.nanoTime();
        new GuicheParteB(DURACAO).atender(5);
        Duration decorrido = Duration.ofNanos(System.nanoTime() - inicio);

        assertTrue(
                decorrido.compareTo(DURACAO.multipliedBy(3)) < 0,
                "esperado paralelo, decorrido " + decorrido.toMillis() + "ms");
    }
}
