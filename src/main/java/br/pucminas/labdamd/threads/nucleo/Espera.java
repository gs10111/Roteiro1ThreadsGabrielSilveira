package br.pucminas.labdamd.threads.nucleo;

import java.time.Duration;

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
}
