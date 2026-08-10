package br.pucminas.labdamd.threads.demo;

import br.pucminas.labdamd.threads.nucleo.Guiche;
import br.pucminas.labdamd.threads.nucleo.MedicaoDeThreads;
import br.pucminas.labdamd.threads.nucleo.MedidorDeThreads;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import br.pucminas.labdamd.threads.partea.GuicheParteA;
import br.pucminas.labdamd.threads.parteb.GuicheParteB;
import br.pucminas.labdamd.threads.partec.GuicheParteC;
import br.pucminas.labdamd.threads.parted.GuicheParteD;
import br.pucminas.labdamd.threads.partee.GuicheParteE;
import java.time.Duration;
import java.util.List;

public final class Demonstracao {

    private final ConfiguracaoDaDemonstracao configuracao;

    public Demonstracao(ConfiguracaoDaDemonstracao configuracao) {
        this.configuracao = configuracao;
    }

    public List<SecaoDaDemonstracao> executar() throws InterruptedException {
        Duration duracao = configuracao.duracaoAtendimento();

        return List.of(
                medir("Parte A", "extends Thread",
                        new GuicheParteA(duracao), configuracao.clientesPartesAeB()),
                medir("Parte B", "implements Runnable",
                        new GuicheParteB(duracao), configuracao.clientesPartesAeB()),
                medir("Parte C", "uma thread de SO por cliente",
                        new GuicheParteC(duracao), configuracao.clientesParteC()),
                medir("Parte D", "ExecutorService com pool fixo de " + configuracao.tamanhoDoPool(),
                        new GuicheParteD(duracao, configuracao.tamanhoDoPool()),
                        configuracao.clientesParteD()),
                medir("Parte E", "Virtual Threads",
                        new GuicheParteE(duracao), configuracao.clientesParteE()));
    }

    private SecaoDaDemonstracao medir(
            String parte, String tecnica, Guiche guiche, int quantidadeDeClientes)
            throws InterruptedException {
        RegistroAtendimentos[] capturado = new RegistroAtendimentos[1];

        MedicaoDeThreads medicao =
                MedidorDeThreads.medir(() -> capturado[0] = guiche.atender(quantidadeDeClientes));
        RegistroAtendimentos registro = capturado[0];

        return new SecaoDaDemonstracao(
                parte,
                tecnica,
                quantidadeDeClientes,
                registro.total(),
                registro.idsDeThreadsUtilizadas().size(),
                registro.carriersUtilizados().size(),
                medicao.threadsAdicionais(),
                medicao.duracao());
    }
}
