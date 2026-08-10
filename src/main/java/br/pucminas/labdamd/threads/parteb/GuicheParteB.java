package br.pucminas.labdamd.threads.parteb;

import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class GuicheParteB implements Guiche {

    private final Duration duracaoAtendimento;

    public GuicheParteB(Duration duracaoAtendimento) {
        this.duracaoAtendimento = duracaoAtendimento;
    }

    @Override
    public RegistroAtendimentos atender(int quantidadeDeClientes) throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        List<Thread> threads = new ArrayList<>();

        for (int idCliente = 1; idCliente <= quantidadeDeClientes; idCliente++) {
            Runnable tarefa = new AtendimentoRunnable(idCliente, registro, duracaoAtendimento);
            threads.add(new Thread(tarefa, "Atendente-" + idCliente));
        }

        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }

        return registro;
    }
}
