package br.pucminas.labdamd.threads.exercicios;

import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import br.pucminas.labdamd.threads.parted.GuicheParteD;
import java.time.Duration;

public final class ComparadorDePools {

    private final Duration duracaoAtendimento;

    public ComparadorDePools(Duration duracaoAtendimento) {
        this.duracaoAtendimento = duracaoAtendimento;
    }

    public ComparacaoDePools comparar(int quantidadeDeClientes, int tamanhoDoPoolFixo)
            throws InterruptedException {
        ResultadoDePool fixo = executar(
                "newFixedThreadPool(" + tamanhoDoPoolFixo + ")",
                new GuicheParteD(duracaoAtendimento, tamanhoDoPoolFixo),
                quantidadeDeClientes);
        ResultadoDePool elastico = executar(
                "newCachedThreadPool()",
                new GuicheComPoolElastico(duracaoAtendimento),
                quantidadeDeClientes);

        return new ComparacaoDePools(fixo, elastico);
    }

    private ResultadoDePool executar(String tipoDePool, Guiche guiche, int quantidadeDeClientes)
            throws InterruptedException {
        long inicio = System.nanoTime();
        RegistroAtendimentos registro = guiche.atender(quantidadeDeClientes);
        Duration duracao = Duration.ofNanos(System.nanoTime() - inicio);

        return new ResultadoDePool(
                tipoDePool,
                registro.clientesAtendidos().size(),
                registro.idsDeThreadsUtilizadas().size(),
                duracao);
    }
}
