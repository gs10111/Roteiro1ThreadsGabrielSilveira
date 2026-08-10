package br.pucminas.labdamd.threads.partec;

import br.pucminas.labdamd.threads.nucleo.Espera;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public final class DetectorDeLimiteDeThreads {

    private final int tetoDeSeguranca;

    public DetectorDeLimiteDeThreads(int tetoDeSeguranca) {
        this.tetoDeSeguranca = tetoDeSeguranca;
    }

    public LimiteDeThreads detectar() {
        List<Thread> sondas = new ArrayList<>();
        CountDownLatch liberacao = new CountDownLatch(1);
        boolean limiteAtingido = false;

        try {
            while (sondas.size() < tetoDeSeguranca) {
                Thread sonda = new Thread(() -> Espera.ate(liberacao), "sonda-" + sondas.size());
                sonda.start();
                sondas.add(sonda);
            }
        } catch (OutOfMemoryError semRecursos) {
            limiteAtingido = true;
        } finally {
            liberacao.countDown();
        }

        encerrar(sondas);
        return new LimiteDeThreads(sondas.size(), limiteAtingido);
    }

    private void encerrar(List<Thread> sondas) {
        for (Thread sonda : sondas) {
            try {
                sonda.join();
            } catch (InterruptedException interrompida) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
