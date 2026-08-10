package br.pucminas.labdamd.threads.parteb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Parte B - AtendimentoRunnable (implements Runnable)")
class AtendimentoRunnableTest {

    @Test
    @DisplayName("implementa Runnable e ainda herda de Funcionario: sem a prisao da heranca unica")
    void herdaDeFuncionarioEImplementaRunnable() {
        AtendimentoRunnable tarefa =
                new AtendimentoRunnable(1, new RegistroAtendimentos(), Duration.ZERO);

        assertInstanceOf(Runnable.class, tarefa);
        assertInstanceOf(Funcionario.class, tarefa);
        assertEquals("Atendente do cliente 1", tarefa.nome());
    }

    @Test
    @DisplayName("a mesma tarefa pode ser executada por varias threads diferentes")
    void mesmaTarefaReutilizadaPorVariasThreads() throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        AtendimentoRunnable tarefa = new AtendimentoRunnable(1, registro, Duration.ZERO);
        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            threads.add(new Thread(tarefa, "Atendente-" + i));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }

        assertEquals(3, registro.total());
        assertEquals(3, registro.idsDeThreadsUtilizadas().size());
        assertEquals(1, registro.clientesAtendidos().size());
    }

    @Test
    @DisplayName("a Thread apenas executa a tarefa: quem nomeia e a Thread, nao a tarefa")
    void nomeVemDaThreadQueExecuta() throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        AtendimentoRunnable tarefa = new AtendimentoRunnable(9, registro, Duration.ZERO);

        Thread thread = new Thread(tarefa, "Atendente-9");
        thread.start();
        thread.join();

        assertEquals("Atendente-9", registro.atendimentos().get(0).nomeThread());
    }
}
