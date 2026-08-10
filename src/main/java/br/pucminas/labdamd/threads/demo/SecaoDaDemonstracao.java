package br.pucminas.labdamd.threads.demo;

import java.time.Duration;
import java.util.List;

public record SecaoDaDemonstracao(
        String parte,
        String tecnica,
        int clientesEsperados,
        int clientesAtendidos,
        int threadsUtilizadas,
        int carriersUtilizados,
        int picoAdicionalDeThreadsDeSo,
        Duration duracao) {

    public List<String> linhas() {
        return List.of(
                "=== " + parte + " | " + tecnica + " ===",
                "  clientes atendidos ............... " + clientesAtendidos + "/" + clientesEsperados,
                "  threads distintas que atenderam .. " + threadsUtilizadas,
                "  carrier threads .................. " + descreverCarriers(),
                "  pico adicional de threads de SO .. +" + picoAdicionalDeThreadsDeSo,
                "  tempo total ...................... " + duracao.toMillis() + "ms");
    }

    private String descreverCarriers() {
        if (carriersUtilizados == 0) {
            return "nao se aplica (threads de plataforma)";
        }
        return String.valueOf(carriersUtilizados);
    }
}
