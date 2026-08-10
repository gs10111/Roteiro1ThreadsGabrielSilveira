package br.pucminas.labdamd.threads.nucleo;

import java.time.Duration;

public record MedicaoDeThreads(int threadsAntes, int picoDeThreads, Duration duracao) {

    public int threadsAdicionais() {
        return picoDeThreads - threadsAntes;
    }
}
