package br.pucminas.labdamd.threads.nucleo;

import java.util.Optional;

public record Atendimento(
        int idCliente,
        long idThread,
        String nomeThread,
        String descricaoThread,
        boolean threadVirtual) {

    public static Atendimento daThreadCorrente(int idCliente) {
        Thread thread = Thread.currentThread();
        return new Atendimento(
                idCliente,
                thread.threadId(),
                thread.getName(),
                thread.toString(),
                thread.isVirtual());
    }

    public Optional<String> carrier() {
        if (!threadVirtual) {
            return Optional.empty();
        }
        int separador = descricaoThread.lastIndexOf('@');
        if (separador < 0) {
            return Optional.empty();
        }
        return Optional.of(descricaoThread.substring(separador + 1));
    }
}
