package br.pucminas.labdamd.threads.nucleo;

@FunctionalInterface
public interface TarefaMensuravel {

    void executar() throws InterruptedException;
}
