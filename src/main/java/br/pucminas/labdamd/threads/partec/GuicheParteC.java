package br.pucminas.labdamd.threads.partec;

import br.pucminas.labdamd.threads.nucleo.Espera;
import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;

public final class GuicheParteC implements Guiche {

    private final Duration duracaoAtendimento;

    public GuicheParteC(Duration duracaoAtendimento) {
        this.duracaoAtendimento = duracaoAtendimento;
    }

    @Override
    public RegistroAtendimentos atender(int quantidadeDeClientes) throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        Thread[] threads = new Thread[quantidadeDeClientes];

        for (int i = 0; i < quantidadeDeClientes; i++) {
            int idCliente = i + 1;
            threads[i] = new Thread(() -> {
                registro.registrar(idCliente);
                Espera.de(duracaoAtendimento);
            }, "Atendente-" + idCliente);
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return registro;
    }
}
