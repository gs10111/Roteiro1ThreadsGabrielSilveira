package br.pucminas.labdamd.threads.parted;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Parte D - GuicheParteD (ExecutorService com pool fixo)")
class GuicheParteDTest {

    private static final Duration DURACAO = Duration.ofMillis(200);
    private static final int TAMANHO_DO_POOL = 4;

    @Test
    @DisplayName("atende os 10 clientes mesmo com apenas 4 threads no pool")
    void atendeTodosOsClientes() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteD(DURACAO, TAMANHO_DO_POOL).atender(10);

        assertEquals(10, registro.total());
        assertEquals(10, registro.clientesAtendidos().size());
    }

    @Test
    @DisplayName("reaproveita as threads: no maximo 4 threads de SO para 10 tarefas")
    void reaproveitaAsThreadsDoPool() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteD(DURACAO, TAMANHO_DO_POOL).atender(10);

        assertTrue(
                registro.idsDeThreadsUtilizadas().size() <= TAMANHO_DO_POOL,
                "threads usadas: " + registro.idsDeThreadsUtilizadas().size());
        assertTrue(registro.idsDeThreadsUtilizadas().size() > 1);
    }

    @Test
    @DisplayName("os nomes das threads do pool se repetem entre as tarefas")
    void nomesDeThreadDoPoolSeRepetem() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteD(DURACAO, TAMANHO_DO_POOL).atender(10);

        assertTrue(registro.nomesDeThreadsUtilizadas().size() < registro.total());
        assertTrue(
                registro.nomesDeThreadsUtilizadas().stream().allMatch(nome -> nome.startsWith("pool-")),
                "nomes: " + registro.nomesDeThreadsUtilizadas());
    }

    @Test
    @DisplayName("10 clientes em um pool de 4 levam 3 rodadas de atendimento")
    void dezClientesEmQuatroThreadsLevamTresRodadas() throws InterruptedException {
        GuicheParteD guiche = new GuicheParteD(DURACAO, TAMANHO_DO_POOL);

        long inicio = System.nanoTime();
        guiche.atender(10);
        Duration decorrido = Duration.ofNanos(System.nanoTime() - inicio);

        assertTrue(
                decorrido.compareTo(DURACAO.multipliedBy(3)) >= 0,
                "decorrido " + decorrido.toMillis() + "ms");
        assertTrue(
                decorrido.compareTo(DURACAO.multipliedBy(5)) < 0,
                "decorrido " + decorrido.toMillis() + "ms");
    }

    @Test
    @DisplayName("shutdown encerra o pool: sem ele o programa nunca terminaria")
    void encerraOPoolAoFinal() throws InterruptedException {
        GuicheParteD guiche = new GuicheParteD(DURACAO, TAMANHO_DO_POOL);

        guiche.atender(4);

        assertTrue(guiche.poolEncerrado());
    }

    @Test
    @DisplayName("as threads do pool sao de plataforma, nao virtuais")
    void threadsDoPoolSaoDePlataforma() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteD(DURACAO, TAMANHO_DO_POOL).atender(8);

        assertEquals(0, registro.quantidadeDeAtendimentosVirtuais());
    }
}
