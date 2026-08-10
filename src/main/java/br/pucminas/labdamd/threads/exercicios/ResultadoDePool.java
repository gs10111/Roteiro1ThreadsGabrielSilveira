package br.pucminas.labdamd.threads.exercicios;

import java.time.Duration;

public record ResultadoDePool(
        String tipoDePool,
        int clientesAtendidos,
        int threadsUtilizadas,
        Duration duracao) {

    public String resumo() {
        return tipoDePool + " | " + clientesAtendidos + " clientes | "
                + threadsUtilizadas + " threads de SO | " + duracao.toMillis() + "ms";
    }
}
