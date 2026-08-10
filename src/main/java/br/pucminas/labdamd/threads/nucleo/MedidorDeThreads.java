package br.pucminas.labdamd.threads.nucleo;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.time.Duration;

public final class MedidorDeThreads {

    private MedidorDeThreads() {
    }

    public static MedicaoDeThreads medir(TarefaMensuravel tarefa) throws InterruptedException {
        ThreadMXBean monitor = ManagementFactory.getThreadMXBean();
        monitor.resetPeakThreadCount();
        int threadsAntes = monitor.getThreadCount();

        long inicio = System.nanoTime();
        tarefa.executar();
        Duration duracao = Duration.ofNanos(System.nanoTime() - inicio);

        return new MedicaoDeThreads(threadsAntes, monitor.getPeakThreadCount(), duracao);
    }
}
