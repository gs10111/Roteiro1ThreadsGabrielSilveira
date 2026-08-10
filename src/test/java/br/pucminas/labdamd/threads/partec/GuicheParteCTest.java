package br.pucminas.labdamd.threads.partec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.labdamd.threads.nucleo.MedicaoDeThreads;
import br.pucminas.labdamd.threads.nucleo.MedidorDeThreads;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Parte C - GuicheParteC (uma thread de SO por cliente)")
class GuicheParteCTest {

    private static final Duration DURACAO = Duration.ofMillis(300);

    @Test
    @DisplayName("cria uma thread de SO distinta para cada cliente")
    void criaUmaThreadDeSoPorCliente() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteC(DURACAO).atender(500);

        assertEquals(500, registro.total());
        assertEquals(500, registro.idsDeThreadsUtilizadas().size());
    }

    @Test
    @DisplayName("todas as threads sao de plataforma, nenhuma virtual")
    void todasAsThreadsSaoDePlataforma() throws InterruptedException {
        RegistroAtendimentos registro = new GuicheParteC(DURACAO).atender(200);

        assertEquals(0, registro.quantidadeDeAtendimentosVirtuais());
    }

    @Test
    @DisplayName("o pico de threads do processo cresce junto com o numero de clientes")
    void picoDeThreadsCresceComOsClientes() throws InterruptedException {
        GuicheParteC guiche = new GuicheParteC(DURACAO);

        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> guiche.atender(500));

        assertTrue(
                medicao.threadsAdicionais() >= 450,
                "threads adicionais medidas: " + medicao.threadsAdicionais());
    }

    @Test
    @Tag("lento")
    @DisplayName("as 10 mil threads nativas do roteiro sao criadas e concluidas")
    void dezMilThreadsNativas() throws InterruptedException {
        GuicheParteC guiche = new GuicheParteC(Duration.ofSeconds(1));

        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> {
            RegistroAtendimentos registro = guiche.atender(10_000);
            assertEquals(10_000, registro.total());
            assertEquals(10_000, registro.idsDeThreadsUtilizadas().size());
        });

        assertTrue(
                medicao.threadsAdicionais() >= 1_000,
                "threads adicionais medidas: " + medicao.threadsAdicionais());
    }

    @Test
    @Tag("lento")
    @DisplayName("criar 10 mil threads de SO custa mais tempo que o proprio atendimento")
    void criarDezMilThreadsCustaMaisQueOAtendimento() throws InterruptedException {
        Duration duracaoDoAtendimento = Duration.ofSeconds(1);
        GuicheParteC guiche = new GuicheParteC(duracaoDoAtendimento);

        MedicaoDeThreads medicao = MedidorDeThreads.medir(() -> guiche.atender(10_000));

        assertTrue(
                medicao.duracao().compareTo(duracaoDoAtendimento.multipliedBy(2)) > 0,
                "tempo total: " + medicao.duracao().toMillis()
                        + "ms para atendimentos de " + duracaoDoAtendimento.toMillis() + "ms");
    }
}
