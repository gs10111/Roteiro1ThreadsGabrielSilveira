package br.pucminas.labdamd.threads.exercicios;

public record Recomendacao(Abordagem abordagem, String justificativa) {

    public String resumo() {
        return abordagem + ": " + justificativa;
    }
}
