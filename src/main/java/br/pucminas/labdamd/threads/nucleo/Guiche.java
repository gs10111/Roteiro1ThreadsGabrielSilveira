package br.pucminas.labdamd.threads.nucleo;

public interface Guiche {

    RegistroAtendimentos atender(int quantidadeDeClientes) throws InterruptedException;
}
