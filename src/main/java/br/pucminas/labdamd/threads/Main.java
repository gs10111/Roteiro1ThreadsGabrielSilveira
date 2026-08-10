package br.pucminas.labdamd.threads;

import br.pucminas.labdamd.threads.demo.ConfiguracaoDaDemonstracao;
import br.pucminas.labdamd.threads.demo.Demonstracao;
import br.pucminas.labdamd.threads.demo.SecaoDaDemonstracao;
import br.pucminas.labdamd.threads.exercicios.ComparacaoDePools;
import br.pucminas.labdamd.threads.exercicios.ComparadorDePools;
import br.pucminas.labdamd.threads.exercicios.InspetorDeThreads;
import br.pucminas.labdamd.threads.exercicios.PerfilDeCarga;
import br.pucminas.labdamd.threads.exercicios.RecomendadorDeAbordagem;
import br.pucminas.labdamd.threads.nucleo.RegistroAtendimentos;
import br.pucminas.labdamd.threads.partee.GuicheParteE;
import java.time.Duration;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws InterruptedException {
        boolean rapido = args.length > 0 && args[0].equalsIgnoreCase("rapido");
        ConfiguracaoDaDemonstracao configuracao = rapido
                ? ConfiguracaoDaDemonstracao.rapida()
                : ConfiguracaoDaDemonstracao.doRoteiro();

        cabecalho(configuracao);
        partesDoRoteiro(configuracao);
        exercicios();
    }

    private static void cabecalho(ConfiguracaoDaDemonstracao configuracao) {
        System.out.println("ROTEIRO 1 - THREADS EM JAVA | LabDAMD - PUC Minas");
        System.out.println("PID do processo da JVM: " + ProcessHandle.current().pid());
        System.out.println("Nucleos disponiveis: " + Runtime.getRuntime().availableProcessors());
        System.out.println("Duracao de cada atendimento: "
                + configuracao.duracaoAtendimento().toMillis() + "ms");
        System.out.println();
    }

    private static void partesDoRoteiro(ConfiguracaoDaDemonstracao configuracao)
            throws InterruptedException {
        for (SecaoDaDemonstracao secao : new Demonstracao(configuracao).executar()) {
            secao.linhas().forEach(System.out::println);
            System.out.println();
        }
    }

    private static void exercicios() throws InterruptedException {
        System.out.println("=== EXERCICIOS DE FIXACAO ===");
        System.out.println();

        exercicioDoPoolElastico();
        exercicioDaVirtualThread();
        exercicioDaAnalogia();
        exercicioDoServidor();
    }

    private static void exercicioDoPoolElastico() throws InterruptedException {
        System.out.println("1) newFixedThreadPool x newCachedThreadPool - o comportamento muda?");

        ComparacaoDePools comparacao =
                new ComparadorDePools(Duration.ofMillis(500)).comparar(10, 4);

        System.out.println("   " + comparacao.poolFixo().resumo());
        System.out.println("   " + comparacao.poolElastico().resumo());
        System.out.println("   resposta: " + (comparacao.comportamentoMuda()
                ? "sim, o pool elastico cria uma thread por tarefa concorrente"
                : "nao"));
        System.out.println();
    }

    private static void exercicioDaVirtualThread() throws InterruptedException {
        System.out.println("2) Thread.currentThread() na Parte E - e uma VirtualThread?");

        RegistroAtendimentos registro = new GuicheParteE(Duration.ofMillis(50)).atender(3);
        registro.atendimentos()
                .forEach(atendimento -> System.out.println("   " + atendimento.descricaoThread()));
        registro.atendimentos()
                .forEach(atendimento -> System.out.println("   " + InspetorDeThreads.resumo(atendimento)));

        System.out.println("   resposta: sim, o tipo e VirtualThread e o nome padrao e vazio");
        System.out.println();
    }

    private static void exercicioDaAnalogia() {
        System.out.println("3) Processo x Thread na analogia do guiche de atendimento:");

        List.of(
                "agencia (predio, mobilia, sistema) ...... processo: memoria e recursos proprios",
                "atendente no guiche ..................... thread: executa dentro da agencia",
                "cadastro de clientes compartilhado ...... memoria compartilhada entre threads",
                "dois atendentes no mesmo cadastro ....... race condition, precisa de sincronizacao",
                "telefonar para outra agencia ............ IPC entre processos",
                "atendente que passa mal ................. excecao derruba o processo todo",
                "gerente que chama o proximo atendente ... escalonador do SO")
                .forEach(linha -> System.out.println("   " + linha));
        System.out.println();
    }

    private static void exercicioDoServidor() {
        System.out.println("4) Servidor com milhares de conexoes simultaneas:");

        RecomendadorDeAbordagem recomendador = new RecomendadorDeAbordagem();
        System.out.println("   10.000 conexoes I/O-bound -> "
                + recomendador.recomendar(10_000, PerfilDeCarga.IO_BOUND).resumo());
        System.out.println("   10.000 tarefas CPU-bound  -> "
                + recomendador.recomendar(10_000, PerfilDeCarga.CPU_BOUND).resumo());
        System.out.println();
    }
}
