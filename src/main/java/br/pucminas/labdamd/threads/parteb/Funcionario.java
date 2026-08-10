package br.pucminas.labdamd.threads.parteb;

public class Funcionario {

    private final String nome;

    public Funcionario(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }

    public String cracha() {
        return "PUC Minas | " + nome;
    }
}
