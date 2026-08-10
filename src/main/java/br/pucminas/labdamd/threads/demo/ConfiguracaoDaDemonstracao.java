package br.pucminas.labdamd.threads.demo;

import java.time.Duration;

public record ConfiguracaoDaDemonstracao(
        Duration duracaoAtendimento,
        int clientesPartesAeB,
        int clientesParteC,
        int clientesParteD,
        int tamanhoDoPool,
        int clientesParteE) {

    public static ConfiguracaoDaDemonstracao doRoteiro() {
        return new ConfiguracaoDaDemonstracao(Duration.ofSeconds(1), 5, 10_000, 10, 4, 100_000);
    }

    public static ConfiguracaoDaDemonstracao rapida() {
        return new ConfiguracaoDaDemonstracao(Duration.ofMillis(100), 5, 200, 10, 4, 1_000);
    }
}
