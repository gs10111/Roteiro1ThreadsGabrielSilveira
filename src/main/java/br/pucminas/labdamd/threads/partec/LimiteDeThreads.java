package br.pucminas.labdamd.threads.partec;

public record LimiteDeThreads(int threadsCriadas, boolean limiteAtingido) {

    public String resumo() {
        if (limiteAtingido) {
            return "OutOfMemoryError ao criar a thread numero " + (threadsCriadas + 1);
        }
        return "teto de seguranca de " + threadsCriadas + " threads alcancado sem erro";
    }
}
