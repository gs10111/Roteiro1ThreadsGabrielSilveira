package br.pucminas.labdamd.threads.nucleo;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;

public final class Espera {

    private Espera() {
    }

    public static void de(Duration duracao) {
        try {
            Thread.sleep(duracao);
        } catch (InterruptedException interrompida) {
            Thread.currentThread().interrupt();
        }
    }

    public static void ate(CountDownLatch liberacao) {
        try {
            liberacao.await();
        } catch (InterruptedException interrompida) {
            Thread.currentThread().interrupt();
        }
    }
}
