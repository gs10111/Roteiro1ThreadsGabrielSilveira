package br.pucminas.labdamd.threads.exercicios;

public record ComparacaoDePools(ResultadoDePool poolFixo, ResultadoDePool poolElastico) {

    public boolean comportamentoMuda() {
        return poolElastico.threadsUtilizadas() > poolFixo.threadsUtilizadas();
    }
}
