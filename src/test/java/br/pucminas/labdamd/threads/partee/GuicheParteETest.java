package br.pucminas.labdamd.threads.partee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.labdamd.threads.nucleo.MedicaoDeThreads;
import br.pucminas.labdamd.threads.nucleo.MedidorDeThreads;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Parte E - GuicheParteE (Virtual Threads)")
class GuicheParteETest {

    private static final Duration DURACAO = Duration.ofMillis(200);

    @Test
    @DisplayName("todo atendimento roda em uma virtual thread")
    void todoAtendimentoRodaEmVirtualThread() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteE(DURACAO).atender(1_000);

        assertEquals(1_000, registro.total());
        assertEquals(1_000, registro.quantidadeDeAtendimentosVirtuais());
    }

    @Test
    @DisplayName("cada cliente ganha sua propria virtual thread")
    void umaVirtualThreadPorCliente() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteE(DURACAO).atender(1_000);

        assertEquals(1_000, registro.idsDeThreadsUtilizadas().size());
    }

    @Test
    @DisplayName("poucas carrier threads de SO sustentam milhares de virtual threads")
    void poucasCarrierThreadsSustentamMuitasVirtuais() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteE(DURACAO).atender(1_000);

        assertTrue(
                registro.carriersUtilizados().size() <= Runtime.getRuntime().availableProcessors(),
                "carriers usados: " + registro.carriersUtilizados());
        assertTrue(registro.carriersUtilizados().size() < registro.total() / 10);
    }

    @Test
    @DisplayName("1000 virtual threads custam quase nada em threads de SO")
    void naoExplodeOPicoDeThreadsDeSo() throws InterruptedException {
        GuicheParteE guiche = new GuicheParteE(DURACAO);

        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> guiche.atender(1_000));

        assertTrue(
                medicao.threadsAdicionais() < 100,
                "threads de SO adicionais: " + medicao.threadsAdicionais());
    }

    @Test
    @DisplayName("os atendimentos concorrem: 1000 clientes nao levam 1000 duracoes")
    void atendimentosAcontecemEmParalelo() throws InterruptedException {
        long inicio = System.nanoTime();
        new GuicheParteE(DURACAO).atender(1_000);
        Duration decorrido = Duration.ofNanos(System.nanoTime() - inicio);

        assertTrue(
                decorrido.compareTo(DURACAO.multipliedBy(5)) < 0,
                "decorrido " + decorrido.toMillis() + "ms");
    }

    @Test
    @Tag("lento")
    @DisplayName("as 100 mil virtual threads do roteiro rodam sem OutOfMemoryError")
    void cemMilVirtualThreads() throws InterruptedException {
        GuicheParteE guiche = new GuicheParteE(Duration.ofSeconds(1));

        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> {
            RegistroAtendimentos registro = guiche.atender(100_000);
            assertEquals(100_000, registro.total());
            assertEquals(100_000, registro.quantidadeDeAtendimentosVirtuais());
        });

        assertTrue(
                medicao.threadsAdicionais() < 1_000,
                "threads de SO adicionais: " + medicao.threadsAdicionais());
    }
}
