package br.pucminas.labdamd.threads.exercicios;

import br.pucminas.labdamd.threads.nucleo.Espera;
import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class GuicheComPoolElastico implements Guiche {

    private final Duration duracaoAtendimento;

    public GuicheComPoolElastico(Duration duracaoAtendimento) {
        this.duracaoAtendimento = duracaoAtendimento;
    }

    @Override
    public RegistroAtendimentos atender(int quantidadeDeClientes) throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        ExecutorService pool = Executors.newCachedThreadPool();

        for (int i = 1; i <= quantidadeDeClientes; i++) {
            int idCliente = i;
            pool.submit(() -> {
                registro.registrar(idCliente);
                Espera.de(duracaoAtendimento);
            });
        }

        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);

        return registro;
    }
}
