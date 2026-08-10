package br.pucminas.labdamd.threads.parted;

import br.pucminas.labdamd.threads.nucleo.Espera;
import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class GuicheParteD implements Guiche {

    private final Duration duracaoAtendimento;
    private final int tamanhoDoPool;
    private volatile boolean poolEncerrado;

    public GuicheParteD(Duration duracaoAtendimento, int tamanhoDoPool) {
        this.duracaoAtendimento = duracaoAtendimento;
        this.tamanhoDoPool = tamanhoDoPool;
    }

    @Override
    public RegistroAtendimentos atender(int quantidadeDeClientes) throws InterruptedException {
        RegistroAtendimentos registro = new RegistroAtendimentos();
        ExecutorService pool = Executors.newFixedThreadPool(tamanhoDoPool);

        for (int i = 1; i <= quantidadeDeClientes; i++) {
            int idCliente = i;
            pool.submit(() -> {
                registro.registrar(idCliente);
                Espera.de(duracaoAtendimento);
            });
        }

        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        poolEncerrado = pool.isTerminated();

        return registro;
    }

    public int tamanhoDoPool() {
        return tamanhoDoPool;
    }

    public boolean poolEncerrado() {
        return poolEncerrado;
    }
}
